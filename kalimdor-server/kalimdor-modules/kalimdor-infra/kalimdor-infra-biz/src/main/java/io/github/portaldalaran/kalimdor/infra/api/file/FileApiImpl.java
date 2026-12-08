package io.github.portaldalaran.kalimdor.infra.api.file;

import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.infra.api.file.dto.FileAccessRespDTO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileAccessRespVO;
import io.github.portaldalaran.kalimdor.infra.service.file.FileAccessService;
import io.github.portaldalaran.kalimdor.infra.service.file.FileService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 文件 API 实现类
 *
 * @author aohee@163.com
 */
@Service
@Validated
public class FileApiImpl implements FileApi {

    private static final Pattern MEDIA_SRC_PATTERN =
            Pattern.compile("<(?:img|video|source)\\b[^>]*?\\bsrc=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

    @Resource
    private FileService fileService;

    @Resource
    private FileAccessService fileAccessService;

    @Override
    public String createFile(byte[] content, String name, String directory, String type) {
        return fileService.createFile(content, name, directory, type);
    }

    @Override
    public String presignGetUrl(String url, Integer expirationSeconds) {
        return fileService.presignGetUrl(url, expirationSeconds);
    }

    @Override
    public FileAccessRespDTO fillAccess(String url) {
        return toDto(fileAccessService.fill(url));
    }

    @Override
    public List<FileAccessRespDTO> fillAccessList(Collection<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return Collections.emptyList();
        }
        List<FileAccessRespDTO> result = new ArrayList<>(urls.size());
        for (FileAccessRespVO vo : fileAccessService.fillAll(urls)) {
            result.add(toDto(vo));
        }
        return result;
    }

    @Override
    public String toAccessUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return url;
        }
        return toAccessUrlMap(List.of(url)).getOrDefault(url, url);
    }

    @Override
    public List<String> toAccessUrls(Collection<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, String> accessMap = toAccessUrlMap(urls);
        List<String> result = new ArrayList<>(urls.size());
        for (String raw : urls) {
            if (StringUtils.isBlank(raw)) {
                result.add(raw);
            } else {
                result.add(accessMap.getOrDefault(raw, raw));
            }
        }
        return result;
    }

    @Override
    public Map<String, String> toAccessUrlMap(Collection<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return Collections.emptyMap();
        }
        List<String> unique = new ArrayList<>(new LinkedHashSet<>(urls));
        unique.removeIf(StringUtils::isBlank);
        if (unique.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new HashMap<>(unique.size());
        List<FileAccessRespDTO> filled = fillAccessList(unique);
        for (int i = 0; i < unique.size(); i++) {
            String raw = unique.get(i);
            FileAccessRespDTO access = i < filled.size() ? filled.get(i) : null;
            if (access != null && StringUtils.isNotBlank(access.getAccessUrl())) {
                result.put(raw, access.getAccessUrl());
            } else {
                result.put(raw, raw);
            }
        }
        return result;
    }

    @Override
    public String rewriteHtmlAccess(String html) {
        if (StringUtils.isBlank(html)) {
            return html;
        }
        Matcher matcher = MEDIA_SRC_PATTERN.matcher(html);
        LinkedHashSet<String> urls = new LinkedHashSet<>();
        while (matcher.find()) {
            String src = matcher.group(1);
            if (StringUtils.isBlank(src) || src.startsWith("data:") || src.startsWith("blob:")) {
                continue;
            }
            urls.add(src);
        }
        if (urls.isEmpty()) {
            return html;
        }
        Map<String, String> replaceMap = new HashMap<>();
        for (Map.Entry<String, String> entry : toAccessUrlMap(urls).entrySet()) {
            if (StringUtils.isNotBlank(entry.getValue()) && !StringUtils.equals(entry.getKey(), entry.getValue())) {
                replaceMap.put(entry.getKey(), entry.getValue());
            }
        }
        if (replaceMap.isEmpty()) {
            return html;
        }
        // 长串先替换，降低签名 query 截断风险
        List<String> keys = new ArrayList<>(replaceMap.keySet());
        keys.sort((a, b) -> Integer.compare(b.length(), a.length()));
        String result = html;
        for (String stable : keys) {
            result = result.replace(stable, replaceMap.get(stable));
        }
        return result;
    }

    private FileAccessRespDTO toDto(FileAccessRespVO vo) {
        return vo == null ? null : BeanUtils.toBean(vo, FileAccessRespDTO.class);
    }

}
