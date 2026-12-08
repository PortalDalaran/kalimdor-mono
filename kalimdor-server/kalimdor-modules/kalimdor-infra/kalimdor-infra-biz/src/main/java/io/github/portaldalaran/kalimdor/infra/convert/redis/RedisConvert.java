package io.github.portaldalaran.kalimdor.infra.convert.redis;

import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.redis.vo.RedisMonitorRespVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.Properties;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RedisConvert {

    RedisConvert INSTANCE = Mappers.getMapper(RedisConvert.class);

    default RedisMonitorRespVO build(Properties info, Long dbSize, Properties commandStats) {
        RedisMonitorRespVO respVO = RedisMonitorRespVO.builder().info(info).dbSize(dbSize)
                .commandStats(new ArrayList<>(commandStats.size())).build();
        commandStats.forEach((key, value) -> {
            respVO.getCommandStats().add(RedisMonitorRespVO.CommandStat.builder()
                    .command(CharSequenceUtils.subAfter((String) key, "cmdstat_", false))
                    .calls(Long.valueOf(CharSequenceUtils.subBetween((String) value, "calls=", ",")))
                    .usec(Long.valueOf(CharSequenceUtils.subBetween((String) value, "usec=", ",")))
                    .build());
        });
        return respVO;
    }

}
