package io.github.portaldalaran.kalimdor.sample.dal.mysql.member;

import io.github.portaldalaran.kalimdor.framework.crypt.CryptHelper;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.member.MemberDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 会员 Mapper
 *
 * @author aohee@163.com
 */
@Mapper
public interface MemberMapper extends BaseMapperX<MemberDO> {

    /**
     * 按手机号精确查询。Lambda eq 不走 TypeHandler，须先 SM4 加密；兼容历史明文行。
     */
    default MemberDO selectByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        MemberDO byCipher = selectOne("phone", CryptHelper.encryptBySM4(phone));
        if (byCipher != null) {
            return byCipher;
        }
        return selectOne("phone", phone);
    }

    /** 按微信 openid 精确查询 */
    default MemberDO selectByWxOpenid(String wxOpenid) {
        return selectOne(MemberDO::getWxOpenid, wxOpenid);
    }

    /** 释放已逻辑删除行占用的手机号唯一索引 */
    int clearDeletedPhone(@Param("cipherPhone") String cipherPhone, @Param("plainPhone") String plainPhone);

    /** 释放已逻辑删除行占用的 openid 唯一索引 */
    int clearDeletedOpenid(@Param("wxOpenid") String wxOpenid);
}
