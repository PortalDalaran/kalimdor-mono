package io.github.portaldalaran.kalimdor.sample.api.member;

import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.crypt.CryptHelper;
import io.github.portaldalaran.kalimdor.sample.api.member.dto.MemberRespDTO;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.member.MemberDO;
import io.github.portaldalaran.kalimdor.sample.dal.mysql.member.MemberMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.sample.constants.ErrorCodeConstants.*;

/**
 * {@link MemberAuthApi} 实现（精简版，覆盖小程序登录所需能力）
 *
 * @author aohee@163.com
 */
@Service
@Validated
public class MemberAuthApiImpl implements MemberAuthApi {

    @Resource
    private MemberMapper memberMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public MemberRespDTO getMember(Long id) {
        MemberDO member = memberMapper.selectById(id);
        return member == null ? null : toDto(member);
    }

    @Override
    public MemberRespDTO getByMobile(String mobile) {
        MemberDO member = memberMapper.selectByPhone(mobile);
        return member == null ? null : toDto(member);
    }

    @Override
    public MemberRespDTO getByWxOpenid(String wxOpenid) {
        MemberDO member = memberMapper.selectByWxOpenid(wxOpenid);
        return member == null ? null : toDto(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrGetByMobile(String mobile, String nickname) {
        return createOrUpdateByMobile(mobile, null, null, nickname, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrUpdateByMobile(String mobile, String wxOpenid, String wxUnionid,
                                       String nickname, String avatarUrl) {
        MemberDO byPhone = memberMapper.selectByPhone(mobile);
        MemberDO byWx = StringUtils.isNotBlank(wxOpenid) ? memberMapper.selectByWxOpenid(wxOpenid) : null;
        if (byPhone != null) {
            if (byWx != null && !byWx.getId().equals(byPhone.getId()) && StringUtils.isBlank(byWx.getPhone())) {
                memberMapper.deleteById(byWx.getId());
            }
            if (StringUtils.isNotBlank(wxOpenid)) {
                MemberDO update = new MemberDO();
                update.setId(byPhone.getId());
                update.setWxOpenid(wxOpenid);
                update.setWxUnionid(wxUnionid);
                memberMapper.updateById(update);
            }
            fillProfileIfBlank(byPhone.getId(), nickname, avatarUrl);
            return byPhone.getId();
        }
        if (byWx != null) {
            MemberDO update = new MemberDO();
            update.setId(byWx.getId());
            update.setPhone(mobile);
            update.setPhoneBindTime(LocalDateTime.now());
            memberMapper.updateById(update);
            fillProfileIfBlank(byWx.getId(), nickname, avatarUrl);
            return byWx.getId();
        }
        return insertMember(mobile, wxOpenid, wxUnionid, nickname, avatarUrl);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrGetByWx(String wxOpenid, String wxUnionid, String nickname, String avatarUrl) {
        MemberDO exists = memberMapper.selectByWxOpenid(wxOpenid);
        if (exists != null) {
            return exists.getId();
        }
        memberMapper.clearDeletedOpenid(wxOpenid);
        MemberDO member = MemberDO.builder()
                .wxOpenid(wxOpenid)
                .wxUnionid(wxUnionid)
                .nickname(StringUtils.defaultIfBlank(nickname, "微信用户"))
                .avatarUrl(avatarUrl)
                .status(CommonStatusEnum.ENABLE.getCode())
                .build();
        try {
            memberMapper.insert(member);
            return member.getId();
        } catch (DataIntegrityViolationException e) {
            MemberDO raced = memberMapper.selectByWxOpenid(wxOpenid);
            if (raced != null) {
                return raced.getId();
            }
            throw e;
        }
    }

    @Override
    public void updateLogin(Long id, String loginIp) {
        MemberDO update = new MemberDO();
        update.setId(id);
        update.setLastLoginTime(LocalDateTime.now());
        if (StringUtils.isNotBlank(loginIp)) {
            String ip = loginIp.trim();
            int comma = ip.indexOf(',');
            if (comma >= 0) {
                ip = ip.substring(0, comma).trim();
            }
            update.setLastLoginIp(ip.length() > 64 ? ip.substring(0, 64) : ip);
        }
        memberMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long bindMobile(Long id, String mobile) {
        MemberDO self = memberMapper.selectById(id);
        if (self == null) {
            throw exception(MEMBER_NOT_EXISTS);
        }
        if (mobile.equals(self.getPhone())) {
            return id;
        }
        MemberDO phoneOwner = memberMapper.selectByPhone(mobile);
        if (phoneOwner != null && !phoneOwner.getId().equals(id)) {
            if (StringUtils.isNotBlank(self.getPhone())) {
                throw exception(MEMBER_MOBILE_EXISTS);
            }
            Long canonicalId = createOrUpdateByMobile(mobile, self.getWxOpenid(), self.getWxUnionid(),
                    self.getNickname(), self.getAvatarUrl());
            if (!canonicalId.equals(id)) {
                memberMapper.deleteById(id);
            }
            return canonicalId;
        }
        memberMapper.clearDeletedPhone(CryptHelper.encryptBySM4(mobile), mobile);
        MemberDO update = new MemberDO();
        update.setId(id);
        update.setPhone(mobile);
        update.setPhoneBindTime(LocalDateTime.now());
        memberMapper.updateById(update);
        return id;
    }

    @Override
    public void bindWx(Long id, String wxOpenid, String wxUnionid) {
        MemberDO other = memberMapper.selectByWxOpenid(wxOpenid);
        if (other != null && !other.getId().equals(id)) {
            throw exception(MEMBER_MOBILE_EXISTS);
        }
        memberMapper.clearDeletedOpenid(wxOpenid);
        MemberDO update = new MemberDO();
        update.setId(id);
        update.setWxOpenid(wxOpenid);
        update.setWxUnionid(wxUnionid);
        memberMapper.updateById(update);
    }

    @Override
    public void updatePassword(Long id, String rawPassword) {
        MemberDO update = new MemberDO();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(rawPassword));
        memberMapper.updateById(update);
    }

    @Override
    public boolean isPasswordMatch(String rawPassword, String encodedPassword) {
        if (StringUtils.isBlank(encodedPassword)) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    private Long insertMember(String mobile, String wxOpenid, String wxUnionid, String nickname, String avatarUrl) {
        memberMapper.clearDeletedPhone(CryptHelper.encryptBySM4(mobile), mobile);
        if (StringUtils.isNotBlank(wxOpenid)) {
            memberMapper.clearDeletedOpenid(wxOpenid);
        }
        MemberDO member = MemberDO.builder()
                .phone(mobile)
                .wxOpenid(wxOpenid)
                .wxUnionid(wxUnionid)
                .nickname(StringUtils.defaultIfBlank(nickname, "用户" + mobile.substring(Math.max(0, mobile.length() - 4))))
                .avatarUrl(avatarUrl)
                .status(CommonStatusEnum.ENABLE.getCode())
                .phoneBindTime(LocalDateTime.now())
                .build();
        memberMapper.insert(member);
        return member.getId();
    }

    private void fillProfileIfBlank(Long id, String nickname, String avatarUrl) {
        if (StringUtils.isBlank(nickname) && StringUtils.isBlank(avatarUrl)) {
            return;
        }
        MemberDO current = memberMapper.selectById(id);
        if (current == null) {
            return;
        }
        MemberDO update = new MemberDO();
        update.setId(id);
        boolean changed = false;
        if (StringUtils.isBlank(current.getNickname()) && StringUtils.isNotBlank(nickname)) {
            update.setNickname(nickname);
            changed = true;
        }
        if (StringUtils.isBlank(current.getAvatarUrl()) && StringUtils.isNotBlank(avatarUrl)) {
            update.setAvatarUrl(avatarUrl);
            changed = true;
        }
        if (changed) {
            memberMapper.updateById(update);
        }
    }

    private MemberRespDTO toDto(MemberDO member) {
        MemberRespDTO dto = BeanUtils.toBean(member, MemberRespDTO.class);
        dto.setHasPassword(StringUtils.isNotBlank(member.getPassword()));
        return dto;
    }
}
