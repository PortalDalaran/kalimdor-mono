package io.github.portaldalaran.kalimdor.infra.service.file;

import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.HMacUtils;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClient;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileAccessRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.file.FileDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.file.FileMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;

/**
 * 文件读访问签发实现：按 configId 签名，刷新只认 HMAC 票。
 *
 * @author aohee@163.com
 */
@Service
@Slf4j
public class FileAccessServiceImpl implements FileAccessService {

    @Value("${kalimdor.file.access-ticket-secret:kalimdor-file-access-ticket}")
    private String ticketSecret;

    @Value("${kalimdor.file.get-expire-seconds:1800}")
    private int getExpireSeconds;

    @Value("${kalimdor.file.ticket-extra-seconds:600}")
    private int ticketExtraSeconds;

    @Resource
    private FileConfigService fileConfigService;

    @Resource
    private FileMapper fileMapper;

    @Resource
    private ImageThumbService imageThumbService;

    @Override
    public FileAccessRespVO fill(String sourceUrl) {
        FileAccessRespVO registered = fillRegistered(sourceUrl);
        if (registered != null) {
            return registered;
        }
        if (StringUtils.isBlank(sourceUrl)) {
            return null;
        }
        String stableHint = HttpContextUtils.removeUrlQuery(sourceUrl);
        // 无 infra_file 记录：已鉴权业务 Convert 兜底按 master path 签发
        OSSClient master = fileConfigService.getMasterFileClient();
        if (master == null) {
            return null;
        }
        String path = master.parsePath(stableHint);
        if (StringUtils.isBlank(path)) {
            return null;
        }
        String stableUrl = StringUtils.contains(stableHint, "://") ? stableHint : master.getStableUrl(path);
        return issue(master.getId(), path, stableUrl);
    }

    @Override
    public FileAccessRespVO fillRegistered(String sourceUrl) {
        if (StringUtils.isBlank(sourceUrl)) {
            return null;
        }
        String stableHint = HttpContextUtils.removeUrlQuery(sourceUrl);
        FileDO file = fileMapper.selectOne(FileDO::getUrl, stableHint);
        if (file == null) {
            OSSClient master = fileConfigService.getMasterFileClient();
            if (master != null) {
                String path = master.parsePath(stableHint);
                if (StringUtils.isNotBlank(path)) {
                    file = fileMapper.selectOne(FileDO::getPath, path);
                }
            }
        }
        if (file == null) {
            return null;
        }
        String url = HttpContextUtils.removeUrlQuery(file.getUrl());
        return issue(file.getConfigId(), file.getPath(), url);
    }

    @Override
    public List<FileAccessRespVO> fillAll(Collection<String> sourceUrls) {
        if (sourceUrls == null || sourceUrls.isEmpty()) {
            return Collections.emptyList();
        }
        List<FileAccessRespVO> result = new ArrayList<>(sourceUrls.size());
        for (String url : sourceUrls) {
            result.add(fill(url));
        }
        return result;
    }

    @Override
    public List<FileAccessRespVO> fillRegisteredAll(Collection<String> sourceUrls) {
        if (sourceUrls == null || sourceUrls.isEmpty()) {
            return Collections.emptyList();
        }
        List<FileAccessRespVO> result = new ArrayList<>();
        for (String url : sourceUrls) {
            FileAccessRespVO vo = fillRegistered(url);
            if (vo != null) {
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public List<FileAccessRespVO> refresh(List<String> tickets) {
        if (tickets == null || tickets.isEmpty()) {
            return Collections.emptyList();
        }
        List<FileAccessRespVO> result = new ArrayList<>();
        for (String ticket : tickets) {
            TicketPayload payload = parseTicket(ticket);
            if (payload == null) {
                continue;
            }
            FileAccessRespVO vo = issue(payload.configId, payload.path, null);
            if (vo != null) {
                vo.setTicket(ticket);
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public FileAccessRespVO issue(Long configId, String path, String stableUrl) {
        if (configId == null || StringUtils.isBlank(path)) {
            return null;
        }
        OSSClient client = fileConfigService.getFileClient(configId);
        if (client == null) {
            log.warn("[issue][configId({}) 客户端不存在]", configId);
            return null;
        }
        String url = StringUtils.isNotBlank(stableUrl)
                ? HttpContextUtils.removeUrlQuery(stableUrl)
                : client.getStableUrl(path);
        String accessUrl = resolveAccessUrl(client, path, url);
        long expireAt = Instant.now().plusSeconds(getExpireSeconds).toEpochMilli();
        FileAccessRespVO vo = new FileAccessRespVO();
        vo.setUrl(url);
        vo.setAccessUrl(accessUrl);
        vo.setExpireAt(expireAt);
        vo.setAccessTicket(buildTicket(configId, path));
        fillThumb(vo, client, configId, path);
        return vo;
    }

    /**
     * 图片文件：签发 400 列表档与 1080 预览档；对象不存在则懒生成。
     * <p>
     * 若当前 path 已是缩略图，不再套生更小/更大档，避免 {@code photo_t400_t1080.jpg}。
     */
    private void fillThumb(FileAccessRespVO vo, OSSClient client, Long configId, String path) {
        if (!ThumbPathUtils.isImagePath(path) || ThumbPathUtils.isThumb(path)) {
            return;
        }
        fillSizedThumb(vo, client, configId, path, ThumbSize.T400, false);
        fillSizedThumb(vo, client, configId, path, ThumbSize.T1080, true);
    }

    /**
     * 签发单个档位；{@code preview=true} 写入 previewUrl，否则写入 thumbUrl
     */
    private void fillSizedThumb(FileAccessRespVO vo, OSSClient client, Long configId, String path,
                                ThumbSize size, boolean preview) {
        try {
            String thumbPath = ThumbPathUtils.derive(path, size);
            if (StringUtils.isBlank(thumbPath)) {
                return;
            }
            if (!client.exists(thumbPath)) {
                String created = ensureThumbObject(client, configId, path, size);
                if (StringUtils.isBlank(created) && !client.exists(thumbPath)) {
                    return;
                }
            }
            String stable = client.getStableUrl(thumbPath);
            String access = resolveAccessUrl(client, thumbPath, stable);
            if (preview) {
                vo.setPreviewUrl(stable);
                vo.setPreviewAccessUrl(access);
            } else {
                vo.setThumbUrl(stable);
                vo.setThumbAccessUrl(access);
            }
        } catch (Exception ex) {
            log.warn("[fillSizedThumb][path({}) size({}) 缩略图签发失败]", path, size, ex);
        }
    }

    /**
     * fill-access 时补生成指定档位缩略图（失败静默，不阻断主图签发）
     *
     * @return 缩略图稳定地址；失败 null
     */
    private String ensureThumbObject(OSSClient client, Long configId, String mainPath, ThumbSize size) {
        try {
            byte[] content = client.getContent(mainPath);
            return imageThumbService.createThumb(configId, mainPath, content, null, size);
        } catch (Exception ex) {
            log.debug("[ensureThumbObject][path({}) size({}) 懒生成缩略图失败]", mainPath, size, ex);
            return null;
        }
    }

    /**
     * 公开桶或本地代理直接返回稳定地址；私有 S3 走预签名 GET
     */
    private String resolveAccessUrl(OSSClient client, String path, String stableUrl) {
        if (client.allowAnonymousGet()) {
            return StringUtils.defaultIfBlank(stableUrl, client.getStableUrl(path));
        }
        try {
            return client.presignGetUrl(path, getExpireSeconds);
        } catch (UnsupportedOperationException ex) {
            return client.getStableUrl(path);
        }
    }

    /**
     * 生成 HMAC 刷新票：base64url(payload).hex(hmac)
     */
    private String buildTicket(Long configId, String path) {
        long expEpochSeconds = Instant.now().plusSeconds((long) getExpireSeconds + ticketExtraSeconds).getEpochSecond();
        String payload = configId + "\n" + path + "\n" + expEpochSeconds;
        String payloadPart = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String sign = signPayload(payload);
        return payloadPart + "." + sign;
    }

    /**
     * 校验票并解析 configId/path；过期或签名错误返回 null
     */
    private TicketPayload parseTicket(String ticket) {
        if (StringUtils.isBlank(ticket) || !ticket.contains(".")) {
            return null;
        }
        int dot = ticket.lastIndexOf('.');
        String payloadPart = ticket.substring(0, dot);
        String sign = ticket.substring(dot + 1);
        try {
            String payload = new String(Base64.getUrlDecoder().decode(payloadPart), StandardCharsets.UTF_8);
            String expected = signPayload(payload);
            if (expected == null || !constantEquals(expected, sign)) {
                return null;
            }
            String[] parts = payload.split("\n", 3);
            if (parts.length != 3) {
                return null;
            }
            long exp = Long.parseLong(parts[2]);
            if (Instant.now().getEpochSecond() > exp) {
                return null;
            }
            TicketPayload result = new TicketPayload();
            result.configId = Long.parseLong(parts[0]);
            result.path = parts[1];
            return result;
        } catch (Exception ex) {
            return null;
        }
    }

    private String signPayload(String payload) {
        byte[] hmac = HMacUtils.sign(HMacUtils.HMAC_SHA256, payload, ticketSecret);
        if (hmac == null) {
            return null;
        }
        return HexFormat.of().formatHex(hmac);
    }

    private static boolean constantEquals(String left, String right) {
        byte[] a = left.getBytes(StandardCharsets.UTF_8);
        byte[] b = right.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    private static class TicketPayload {
        private Long configId;
        private String path;
    }

}
