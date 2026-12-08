package io.github.portaldalaran.kalimdor.framework.fio.excel.utils;

import cn.idev.excel.ExcelReader;
import cn.idev.excel.FastExcelFactory;
import cn.idev.excel.converters.longconverter.LongStringConverter;
import cn.idev.excel.read.metadata.ReadSheet;
import cn.idev.excel.write.builder.ExcelWriterSheetBuilder;
import io.github.portaldalaran.kalimdor.framework.fio.constant.ErrorCodeFioConstants;
import io.github.portaldalaran.kalimdor.framework.fio.excel.handler.ColumnWidthMatchStyleStrategy;
import io.github.portaldalaran.kalimdor.framework.fio.excel.handler.SelectSheetWriteHandler;
import io.github.portaldalaran.kalimdor.framework.fio.excel.listener.ExcelImportByListListener;
import io.github.portaldalaran.kalimdor.framework.fio.excel.vo.ImportExcelRespVO;
import io.github.portaldalaran.kalimdor.framework.fio.excel.vo.ImportExcelResultVO;
import io.github.portaldalaran.kalimdor.framework.fio.exception.FioException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * Excel 工具类
 *
 * @author AronKen
 */
@Slf4j
public class ExcelUtils {
    /**
     * 导入excel数据处理模式，自动模式
     */
    public static final String AUTO_MODE = "auto";
    /**
     * 导入excel数据处理模式，插入模式
     */
    public static final String INSERT_MODE = "insert";
    /**
     * 导入excel数据处理模式，覆盖模式
     */
    public static final String OVERRIDE_MODE = "override";

    private ExcelUtils() {

    }

    /**
     * 组装返回消息
     *
     * @param importExcelRespVO resp VO
     * @param resultVO          resultVO
     * @param isSave            save or update
     */
    public static void successResult(ImportExcelRespVO importExcelRespVO, ImportExcelResultVO resultVO, Boolean isSave) {
        if (Boolean.TRUE.equals(isSave)) {
            importExcelRespVO.getInsertSuccess().add(resultVO);
        } else {
            importExcelRespVO.getUpdateSuccess().add(resultVO);
        }
    }

    /**
     * 组装返回文件名称
     *
     * @param inputName  传入导出文件名
     * @param createName 默认导出文件名
     * @param suffix     文件后续
     * @return 文件名
     */
    public static String getFileName(String inputName, String createName, String suffix) {
        return String.join("",
                StringUtils.isNotBlank(inputName) ? inputName.trim() : createName,
                "_",
                DateFormatUtils.format(new Date(), "yyyyMMddHHssmm"),
                StringUtils.isNotBlank(suffix) ? suffix.trim() : "xlsx");
    }


    /**
     * 将列表以 Excel 响应给前端
     *
     * @param response  响应
     * @param filename  文件名
     * @param sheetName Excel sheet 名
     * @param head      Excel head 头
     * @param data      数据列表哦
     * @param <T>       泛型，保证 head 和 data 类型的一致性
     * @throws IOException 写入失败的情况
     */
    public static <T> void write(HttpServletResponse response, String filename, String sheetName,
                                 Class<T> head, List<T> data) throws IOException {
        // 输出 Excel
        FastExcelFactory.write(response.getOutputStream(), head)
                // 不要自动关闭，交给 Servlet 自己处理
                .autoCloseStream(false)
                // 基于 column 长度，自动适配。最大 255 宽度
                .registerWriteHandler(new ColumnWidthMatchStyleStrategy())
                .registerWriteHandler(new SelectSheetWriteHandler(head))
                .registerConverter(new LongStringConverter())
                .sheet(sheetName).doWrite(data);
        // 设置 header 和 contentType。写在最后的原因是，避免报错时，响应 contentType 已经被修改了
        response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
    }

    /**
     * 将列表以 Excel 响应给前端
     *
     * @param response                响应
     * @param filename                文件名
     * @param sheetName               Excel sheet 名
     * @param head                    Excel head 头
     * @param data                    数据列表哦
     * @param excludeColumnFiledNames 排除字段列表
     * @param includeColumnFiledNames 限定字段列表
     * @param <T>                     泛型，保证 head 和 data 类型的一致性
     * @throws IOException 写入失败的情况
     */
    public static <T> void write(HttpServletResponse response, String filename, String sheetName,
                                 Class<T> head, List<T> data, List<String> excludeColumnFiledNames, List<String> includeColumnFiledNames) throws IOException {
        // 输出 Excel
        ExcelWriterSheetBuilder builder = FastExcelFactory.write(response.getOutputStream(), head)
                // 不要自动关闭，交给 Servlet 自己处理
                .autoCloseStream(false)
                // 基于 column 长度，自动适配。最大 255 宽度
                .registerWriteHandler(new ColumnWidthMatchStyleStrategy())
                .registerWriteHandler(new SelectSheetWriteHandler(head))
                .registerConverter(new LongStringConverter())
                .sheet(sheetName);
        //如果限定了字段列表
        if (Objects.nonNull(includeColumnFiledNames) && !includeColumnFiledNames.isEmpty()) {
            builder.includeColumnFieldNames(includeColumnFiledNames);
        }
        if (Objects.nonNull(excludeColumnFiledNames) && !excludeColumnFiledNames.isEmpty()) {
            builder.excludeColumnFieldNames(excludeColumnFiledNames);
        }

        builder.doWrite(data);
        // 设置 header 和 contentType。写在最后的原因是，避免报错时，响应 contentType 已经被修改了
        response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
    }

    public static <T> List<T> readAllSync(MultipartFile file, Class<T> head) throws IOException {
        return FastExcelFactory.read(file.getInputStream(), head, null)
                // 不要自动关闭，交给 Servlet 自己处理
                .autoCloseStream(false)
                .doReadAllSync();
    }

    /**
     * @param file httpFile
     * @param head head Class
     * @param <T>  class
     * @return T List
     */
    public static <T> List<T> read(MultipartFile file, Class<T> head) {
        ExcelReader excelReader = null;
        List<T> result = new ArrayList<>();
        try {
            excelReader = FastExcelFactory.read(file.getInputStream()).head(head).build();
            List<ReadSheet> importSheetlist = new ArrayList<>();
            for (ReadSheet sheet : excelReader.excelExecutor().sheetList()) {
                if (sheet == null) {
                    continue;
                }
                if (sheet.getSheetNo() == null && sheet.getSheetName() == null) {
                    if (log.isDebugEnabled()) {
                        log.debug("The first is read by default.");
                    }
                    ReadSheet readSheet = FastExcelFactory.readSheet(0).head(head).registerReadListener(new ExcelImportByListListener<T>(result) {
                    }).build();
                    importSheetlist.add(readSheet);

                } else {
                    ReadSheet readSheet = FastExcelFactory.readSheet(sheet.getSheetNo()).head(head).registerReadListener(new ExcelImportByListListener<T>(result) {
                    }).build();
                    importSheetlist.add(readSheet);
                }
            }
            excelReader.read(importSheetlist);
        } catch (Exception e) {
            log.error("import excel error", e);
            if (e instanceof FioException fioException) {
                throw fioException;
            } else {
                throw new FioException(ErrorCodeFioConstants.EXCEL_SAVE_FAILED);
            }
        } finally {
            if (excelReader != null) {
                excelReader.finish();
            }
        }
        return result;
    }

    /**
     * 列索引转列名
     *
     * @param index 列号, 从0开始
     * @return 0-》A; 1-》B...26-》AA
     */
    public static String indexToColName(int index) {
        if (index < 0) {
            return null;
        }
        final StringBuilder colName = new StringBuilder();
        do {
            if (!colName.isEmpty()) {
                index--;
            }
            int remainder = index % 26;
            colName.append((char) (remainder + 'A'));
            index = (index - remainder) / 26;
        } while (index > 0);
        return colName.reverse().toString();
    }

}
