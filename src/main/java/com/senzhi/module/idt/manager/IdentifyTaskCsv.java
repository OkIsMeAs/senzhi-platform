package com.senzhi.module.idt.manager;

import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.regex.Pattern;

import com.senzhi.module.idt.vo.IdentifyTaskVO;

/** 每次导出创建一个写入器。带 BOM 便于 Excel 识别中文。 */
public final class IdentifyTaskCsv { // 逐行输出任务 CSV 并防止单元格文本被当作公式
    private static final Pattern FORMULA = Pattern.compile("^[\\s\\p{Z}\\uFEFF]*[=+@\\-＝＋＠－]"); // 将「Pattern.compile("^[\\s\\p{Z}\\uFEFF]*[=+@\\-＝＋＠－]")」保存到匹配可能被表格软件当作公式的文本的规则（FORMULA）
    private final PrintWriter output; // 声明用于保存output的字段或局部变量 output
    private final SimpleDateFormat date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); // 将「new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")」保存到date

    public IdentifyTaskCsv(PrintWriter output) { // 声明 IdentifyTaskCsv 的构造方法，建立新实例的初始状态
        this.output = output; // 将output保存到output
        output.write('\uFEFF'); // 先写入 UTF-8 BOM，便于表格软件识别中文编码
        row("任务编号", "提交时间", "提交人ID", "提交人", "任务类型", "文件名", "状态", "物种", "学名", // 向 CSV 写入一行，并处理引号与公式风险
                "个体编号", "目标数量", "模型置信度（0–1）", "耗时（毫秒）", "模型", "错误码", "失败原因"); // 补充提示词或字符串的这一行内容
    } // 结束当前代码块

    public void write(IdentifyTaskVO task) { // 把一条任务的展示数据写成 CSV 记录
        row(task.getTaskNo(), task.getCreateTime() == null ? "" : date.format(task.getCreateTime()), // 向 CSV 写入一行，并处理引号与公式风险
                task.getSubmitterId(), task.getSubmitterName(), task.getTaskTypeName(), task.getFileName(), // 依次导出提交人编号、姓名、任务类型和原始文件名
                task.getStatus(), task.getTopSpeciesName(), task.getTopScientificName(), task.getTopIndividualNo(), // 接着导出任务状态、首选物种中名和学名及参考个体编号
                task.getTargetCount(), task.getTopScore(), task.getCostMs(), task.getModelName(), // 继续导出目标总数、首选置信度、执行耗时和模型名称
                task.getErrorCode(), task.getErrorMsg()); // 最后输出失败错误码和原因，再结束当前 CSV 行的写入调用
    } // 结束当前代码块

    private void row(Object... cells) { // 向 CSV 写入一行，并处理引号与公式风险
        for (int i = 0; i < cells.length; i++) { // 按循环起点、条件及步长逐次处理 「int i = 0; i < cells.length; i++」
            if (i > 0) { // 检查 「i > 0」，条件成立时进入分支
                output.write(','); // 在相邻字段之间写入 CSV 分隔符
            } // 结束当前代码块
            String value = cells[i] == null ? "" : cells[i].toString(); // 将「cells[i] == null ? "" : cells[i].toString()」保存到value
            // 文件名、姓名和返回文本可能以电子表格公式起始符开头。
            if (FORMULA.matcher(value).find()) { // 检查 「FORMULA.matcher(value).find()」，条件成立时进入分支
                value = "'" + value; // 将「"'" + value」保存到value
            } // 结束当前代码块
            output.write('"' + value.replace("\"", "\"\"") + '"'); // 调用 write，把一条任务的展示数据写成 CSV 记录
        } // 结束当前代码块
        output.write("\r\n"); // 写入 CRLF 结束当前 CSV 记录
    } // 结束当前代码块
} // 结束当前代码块
