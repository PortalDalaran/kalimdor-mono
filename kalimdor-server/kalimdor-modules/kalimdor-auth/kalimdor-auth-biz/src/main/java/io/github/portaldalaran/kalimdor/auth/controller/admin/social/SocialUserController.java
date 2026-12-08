package io.github.portaldalaran.kalimdor.auth.controller.admin.social;

import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialUserBindReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserBindReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserUnbindReqVO;
import io.github.portaldalaran.kalimdor.auth.convert.social.SocialUserConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.social.SocialUserDO;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialUserService;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils.convertList;
import static io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder.getLoginUserId;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-社交用户
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/auth/social-user")
@Validated
public class SocialUserController {

    @Resource
    private SocialUserService socialUserService;

    /**
     * 社交绑定使用code授权码
     *
     * @param reqVO 绑定信息
     * @return 是否成功
     */
    @PostMapping("/bind")
    public CommonResult<Boolean> socialBind(@RequestBody @Valid SocialUserBindReqVO reqVO) {
        socialUserService.bindSocialUser(new SocialUserBindReqDTO().setSocialType(reqVO.getType())
                .setCode(reqVO.getCode()).setState(reqVO.getState())
                .setUserId(getLoginUserId()).setUserType(UserTypeEnum.ADMIN.getCode()));
        return CommonResult.success(true);
    }

    /**
     * 取消社交绑定
     *
     * @param reqVO 解绑信息
     * @return 是否成功
     */
    @DeleteMapping("/unbind")
    public CommonResult<Boolean> socialUnbind(@RequestBody SocialUserUnbindReqVO reqVO) {
        socialUserService.unbindSocialUser(getLoginUserId(), UserTypeEnum.ADMIN.getCode(), reqVO.getType(), reqVO.getOpenid());
        return CommonResult.success(true);
    }

    /**
     * 获得绑定社交用户列表
     *
     * @return
     */
    @GetMapping("/get-bind-list")
    public CommonResult<List<SocialUserRespVO>> getBindSocialUserList() {
        List<SocialUserDO> list = socialUserService.getSocialUserList(getLoginUserId(), UserTypeEnum.ADMIN.getCode());
        return success(convertList(list, socialUser -> new SocialUserRespVO()
                .setId(socialUser.getId()).setType(socialUser.getType()).setOpenid(socialUser.getOpenid())
                .setNickname(socialUser.getNickname()).setAvatar(socialUser.getNickname())));
    }


    /**
     * 获得社交用户
     *
     * @param id 编号
     * @return 社交用户
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('auth:social-user:query')")
    public CommonResult<SocialUserRespVO> getSocialUser(@RequestParam("id") Long id) {
        SocialUserDO socialUser = socialUserService.getSocialUser(id);
        SocialUserRespVO respVO = SocialUserConvert.INSTANCE.convertResp(socialUser);
        return success(respVO);
    }

    /**
     * 获得社交用户分页
     *
     * @param pageVO 分页查询
     * @return 社交用户分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('auth:social-user:query')")
    public CommonResult<PageResult<SocialUserRespVO>> getSocialUserPage(@Valid SocialUserPageReqVO pageVO) {
        PageResult<SocialUserDO> pageResult = socialUserService.getSocialUserPage(pageVO);
        PageResult<SocialUserRespVO> result = SocialUserConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }
}
