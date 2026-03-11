package com.system.utils;

import freemarker.template.Configuration;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class WordTemplateUtil {

    private final Configuration configuration;

    public WordTemplateUtil() {
        this.configuration = new Configuration(Configuration.VERSION_2_3_30);
        this.configuration.setDefaultEncoding("UTF-8");
        this.configuration.setClassForTemplateLoading(this.getClass(), "/templates");
    }

    /**
     * 生成Word文档 - 使用POI
     */
    public byte[] generateWordDocument(Map<String, Object> data) throws Exception {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // 添加标题
            addTitle(document, (String) data.getOrDefault("reportType", "技能分析报告"));

            // 添加学生基本信息
            addStudentInfo(document, data);

            // 添加技能信息
            addSkillsInfo(document, data);

            // 添加证书信息
            addCertificatesInfo(document, data);

            // 添加AI分析内容
            addAIAnalysis(document, data);

            // 添加生成日期
            addGenerateDate(document, data);

            document.write(outputStream);
            log.info("Word文档生成成功，文件大小: {} bytes", outputStream.size());
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("生成Word文档失败: {}", e.getMessage(), e);
            throw new RuntimeException("文档生成失败", e);
        }
    }

    /**
     * 添加标题
     */
    private void addTitle(XWPFDocument document, String title) {
        XWPFParagraph titleParagraph = document.createParagraph();
        titleParagraph.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);
        titleRun.setFontSize(24);
        titleRun.setFontFamily("宋体");

        // 添加空行
        document.createParagraph();
    }

    /**
     * 添加学生基本信息
     */
    private void addStudentInfo(XWPFDocument document, Map<String, Object> data) {
        addSectionTitle(document, "一、学生基本信息");

        // 创建表格
        XWPFTable table = document.createTable(2, 2);
        table.setWidth("100%");

        // 设置表格样式
        CTTbl ctTbl = table.getCTTbl();
        CTTblPr tblPr = ctTbl.getTblPr() != null ? ctTbl.getTblPr() : ctTbl.addNewTblPr();
        CTTblWidth tblWidth = tblPr.addNewTblW();
        tblWidth.setType(STTblWidth.DXA);
        tblWidth.setW(BigInteger.valueOf(9072));

        // 填充表格内容
        table.getRow(0).getCell(0).setText("学生姓名");
        table.getRow(0).getCell(1).setText((String) data.getOrDefault("studentName", "-"));
        table.getRow(1).getCell(0).setText("学历层次");
        table.getRow(1).getCell(1).setText((String) data.getOrDefault("educationLevel", "-"));

        document.createParagraph(); // 空行
    }

    /**
     * 添加技能信息
     */
    @SuppressWarnings("unchecked")
    private void addSkillsInfo(XWPFDocument document, Map<String, Object> data) {
        addSectionTitle(document, "二、技能掌握情况");

        List<Map<String, String>> skills = (List<Map<String, String>>) data.get("skills");
        if (skills != null && !skills.isEmpty()) {
            // 创建技能表格
            XWPFTable table = document.createTable(skills.size() + 1, 3);
            table.setWidth("100%");

            // 表头
            table.getRow(0).getCell(0).setText("技能名称");
            table.getRow(0).getCell(1).setText("掌握程度");
            table.getRow(0).getCell(2).setText("描述");

            // 表格内容
            for (int i = 0; i < skills.size(); i++) {
                Map<String, String> skill = skills.get(i);
                table.getRow(i + 1).getCell(0).setText(skill.getOrDefault("name", "-"));
                table.getRow(i + 1).getCell(1).setText(skill.getOrDefault("level", "-"));
                table.getRow(i + 1).getCell(2).setText(skill.getOrDefault("description", "-"));
            }
        } else {
            XWPFParagraph paragraph = document.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText("暂无技能信息");
        }

        document.createParagraph(); // 空行
    }

    /**
     * 添加证书信息
     */
    @SuppressWarnings("unchecked")
    private void addCertificatesInfo(XWPFDocument document, Map<String, Object> data) {
        addSectionTitle(document, "三、证书获得情况");

        List<String> certificates = (List<String>) data.get("certificates");
        if (certificates != null && !certificates.isEmpty()) {
            for (int i = 0; i < certificates.size(); i++) {
                XWPFParagraph paragraph = document.createParagraph();
                XWPFRun run = paragraph.createRun();
                run.setText((i + 1) + ". " + certificates.get(i));
            }
        } else {
            XWPFParagraph paragraph = document.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText("暂无证书信息");
        }

        document.createParagraph(); // 空行
    }

    /**
     * 添加AI分析内容
     */
    private void addAIAnalysis(XWPFDocument document, Map<String, Object> data) {
        addSectionTitle(document, "四、AI技能分析");
        addContent(document, (String) data.getOrDefault("skillAnalysis", "暂无技能分析"));

        addSectionTitle(document, "五、优势分析");
        addContent(document, (String) data.getOrDefault("advantageAnalysis", "暂无优势分析"));

        addSectionTitle(document, "六、职业建议");
        addContent(document, (String) data.getOrDefault("careerRecommendations", "暂无职业建议"));

        addSectionTitle(document, "七、分析总结");
        addContent(document, (String) data.getOrDefault("summary", "暂无总结信息"));
    }

    /**
     * 添加生成日期
     */
    private void addGenerateDate(XWPFDocument document, Map<String, Object> data) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.RIGHT);

        XWPFRun run = paragraph.createRun();
        run.setText("生成日期：" + data.getOrDefault("generateDate", "-"));
        run.setItalic(true);
    }

    /**
     * 添加章节标题
     */
    private void addSectionTitle(XWPFDocument document, String title) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(title);
        run.setBold(true);
        run.setFontSize(16);
        run.setFontFamily("宋体");
    }

    /**
     * 添加内容
     */
    private void addContent(XWPFDocument document, String content) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setIndentationFirstLine(400); // 首行缩进

        XWPFRun run = paragraph.createRun();
        run.setText(content);
        run.setFontSize(12);
        run.setFontFamily("宋体");
    }

    /**
     * 检查模板文件是否存在
     */
    public boolean checkTemplateExists() {
        try {
            return getClass().getResourceAsStream("/templates/report-template.ftl") != null;
        } catch (Exception e) {
            log.error("检查模板文件失败: {}", e.getMessage());
            return false;
        }
    }
}