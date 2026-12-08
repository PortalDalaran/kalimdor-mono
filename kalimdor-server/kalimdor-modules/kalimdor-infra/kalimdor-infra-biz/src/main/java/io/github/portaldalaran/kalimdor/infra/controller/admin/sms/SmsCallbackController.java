package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.commons.http.RequestUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.sms.core.enums.SmsChannelEnum;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsSendService;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 短信回调
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/infra/sms/callback")
public class SmsCallbackController {

    @Resource
    private SmsSendService smsSendService;

    /**
     * 阿里云短信的回调
     *
     * @apiNote 参见 https://help.aliyun.com/document_detail/120998.html 文档
     */
    @PostMapping("/aliyun")
    @PermitAll
    public CommonResult<Boolean> receiveAliyunSmsStatus(HttpServletRequest request) throws Throwable {
        String text = RequestUtils.getBody(request);
        smsSendService.receiveSmsStatus(SmsChannelEnum.ALIYUN.getCode(), text);
        return success(true);
    }

    /**
     * 腾讯云短信的回调
     *
     * @apiNote 参见 https://cloud.tencent.com/document/product/382/52077 文档
     */
    @PostMapping("/tencent")
    @PermitAll
    public CommonResult<Boolean> receiveTencentSmsStatus(HttpServletRequest request) throws Throwable {
        String text = RequestUtils.getBody(request);
        smsSendService.receiveSmsStatus(SmsChannelEnum.TENCENT.getCode(), text);
        return success(true);
    }

    /**
     * 华为云短信的回调
     *
     * @apiNote 参见 https://support.huaweicloud.com/api-msgsms/sms_05_0003.html 文档
     */
    @PostMapping("/huawei")
    @PermitAll
    public CommonResult<Boolean> receiveHuaweiSmsStatus(@RequestBody String requestBody) throws Throwable {
        smsSendService.receiveSmsStatus(SmsChannelEnum.HUAWEI.getCode(), requestBody);
        return success(true);
    }

    /**
     * 七牛云短信的回调
     *
     * @apiNote 参见 https://developer.qiniu.com/sms/5910/message-push 文档
     */
    @PostMapping("/qiniu")
    @PermitAll
    public CommonResult<Boolean> receiveQiniuSmsStatus(@RequestBody String requestBody) throws Throwable {
        smsSendService.receiveSmsStatus(SmsChannelEnum.QINIU.getCode(), requestBody);
        return success(true);
    }

    /**
     * 京东云短信的回调
     *
     * @apiNote 参见 https://docs.jdcloud.com/cn/text-message/java 短信回执说明；回调需返回 {@code {"status": true}}
     */
    @PostMapping("/jdcloud")
    @PermitAll
    public Map<String, Boolean> receiveJdCloudSmsStatus(@RequestBody String requestBody) throws Throwable {
        smsSendService.receiveSmsStatus(SmsChannelEnum.JINGDONG.getCode(), requestBody);
        return Map.of("status", true);
    }
}