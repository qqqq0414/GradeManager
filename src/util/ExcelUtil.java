package util;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel工具类 (使用POI的HSSF, 生成.xls格式)
 * 导出: 成绩表 -> xls文件
 * 导入: 按模板填好 -> 解析成List
 */
public class ExcelUtil {

    /**
     * 导出成绩表到输出流
     * rows每行需包含: student_no, name, score (列名与列标题对应)
     */
    public static void exportScore(List<Map<String, Object>> rows, OutputStream out) throws IOException {
        Workbook wb = new HSSFWorkbook();
        Sheet sheet = wb.createSheet("成绩表");

        // 表头样式
        CellStyle headStyle = wb.createCellStyle();
        Font headFont = wb.createFont();
        headFont.setBold(true);
        headStyle.setFont(headFont);

        String[] headers = {"学号", "姓名", "成绩"};
        Row headRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headStyle);
        }

        // 数据行
        int rowIdx = 1;
        for (Map<String, Object> row : rows) {
            Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(String.valueOf(row.get("student_no")));
            r.createCell(1).setCellValue(String.valueOf(row.get("name")));
            Object score = row.get("score");
            if (score != null) {
                r.createCell(2).setCellValue(Double.parseDouble(score.toString()));
            } else {
                r.createCell(2).setCellValue("缺考");
            }
        }

        // 自适应列宽
        sheet.setColumnWidth(0, 4500);
        sheet.setColumnWidth(1, 4500);
        sheet.setColumnWidth(2, 3000);

        wb.write(out);
        wb.close();
    }

    /**
     * 解析导入的xls成绩文件
     * 约定模板: 第1列学号, 第2列姓名, 第3列成绩
     * 返回 List<Map>: {student_no, score}
     */
    public static List<Map<String, Object>> parseScore(InputStream in) throws IOException {
        List<Map<String, Object>> result = new ArrayList<>();
        Workbook wb = new HSSFWorkbook(in);
        Sheet sheet = wb.getSheetAt(0);

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {   // 跳过表头
            Row row = sheet.getRow(i);
            if (row == null) continue;
            Cell noCell = row.getCell(0);
            Cell scoreCell = row.getCell(2);
            if (noCell == null) continue;

            Map<String, Object> item = new HashMap<>();
            item.put("student_no", noCell.toString().trim());
            if (scoreCell == null) {
                item.put("score", null);   // 缺考
            } else {
                try {
                    // 数字单元格直接取数值; 文本格式的数字也兼容
                    item.put("score", scoreCell.getCellType() == CellType.NUMERIC
                            ? scoreCell.getNumericCellValue()
                            : Double.parseDouble(scoreCell.toString().trim()));
                } catch (NumberFormatException e) {
                    item.put("score", null);   // 非数字视为缺考
                }
            }
            result.add(item);
        }
        wb.close();
        return result;
    }
}
