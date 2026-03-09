package com.campus.textbook.service;

import com.campus.textbook.entity.Textbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TextbookCatalogService {

    private static final String DEFAULT_CATEGORY = "公共课";

    private static final Map<String, List<CatalogTemplate>> CATALOG = Map.of(
            "计算机", List.of(
                    new CatalogTemplate("数据结构与算法分析", "严蔚敏", "清华大学出版社", "算法与结构"),
                    new CatalogTemplate("操作系统原理与实践", "汤小丹", "机械工业出版社", "系统核心"),
                    new CatalogTemplate("计算机网络", "谢希仁", "电子工业出版社", "网络通信"),
                    new CatalogTemplate("数据库系统概论", "王珊", "高等教育出版社", "数据组织"),
                    new CatalogTemplate("Java Web 开发基础", "黑马程序员", "人民邮电出版社", "Web 实战"),
                    new CatalogTemplate("软件工程导论", "张海藩", "清华大学出版社", "工程方法"),
                    new CatalogTemplate("Python 程序设计", "董付国", "人民邮电出版社", "编程入门"),
                    new CatalogTemplate("人工智能基础", "周志华", "机械工业出版社", "智能计算")
            ),
            "数学", List.of(
                    new CatalogTemplate("高等数学", "同济大学数学系", "高等教育出版社", "基础数学"),
                    new CatalogTemplate("线性代数", "同济大学数学系", "高等教育出版社", "矩阵方法"),
                    new CatalogTemplate("概率论与数理统计", "盛骤", "高等教育出版社", "概率统计"),
                    new CatalogTemplate("离散数学", "左孝凌", "上海科学技术文献出版社", "逻辑结构"),
                    new CatalogTemplate("数值分析", "李庆扬", "清华大学出版社", "计算方法"),
                    new CatalogTemplate("数学建模方法", "姜启源", "高等教育出版社", "建模思维"),
                    new CatalogTemplate("复变函数", "钟玉泉", "高等教育出版社", "复分析"),
                    new CatalogTemplate("常微分方程", "丁同仁", "高等教育出版社", "方程理论")
            ),
            "英语", List.of(
                    new CatalogTemplate("大学英语综合教程", "何兆熊", "上海外语教育出版社", "综合英语"),
                    new CatalogTemplate("学术英语写作", "蔡基刚", "复旦大学出版社", "学术表达"),
                    new CatalogTemplate("英语听说教程", "王守仁", "外语教学与研究出版社", "听说训练"),
                    new CatalogTemplate("新视野大学英语读写教程", "郑树棠", "外语教学与研究出版社", "读写进阶"),
                    new CatalogTemplate("大学英语语法精讲", "章振邦", "外语教学与研究出版社", "语法梳理"),
                    new CatalogTemplate("英语阅读与思辨", "文秋芳", "外语教学与研究出版社", "阅读思辨"),
                    new CatalogTemplate("商务英语基础", "王立非", "清华大学出版社", "商务沟通"),
                    new CatalogTemplate("四六级考试技巧", "新东方考试研究中心", "群言出版社", "应试提分")
            ),
            "文学", List.of(
                    new CatalogTemplate("中国现代文学史", "钱理群", "北京大学出版社", "现代文学"),
                    new CatalogTemplate("外国文学选读", "郑克鲁", "高等教育出版社", "世界文学"),
                    new CatalogTemplate("古代汉语", "王力", "中华书局", "语言经典"),
                    new CatalogTemplate("写作与表达", "叶圣陶", "人民文学出版社", "写作训练"),
                    new CatalogTemplate("文学理论导引", "童庆炳", "高等教育出版社", "理论基础"),
                    new CatalogTemplate("中国古代文学作品选", "袁行霈", "高等教育出版社", "古典阅读"),
                    new CatalogTemplate("新闻采访与写作", "刘海贵", "复旦大学出版社", "传播写作"),
                    new CatalogTemplate("现代汉语", "黄伯荣", "高等教育出版社", "语言系统")
            ),
            "医学", List.of(
                    new CatalogTemplate("系统解剖学", "柏树令", "人民卫生出版社", "人体结构"),
                    new CatalogTemplate("生理学", "朱大年", "人民卫生出版社", "生命机能"),
                    new CatalogTemplate("病理学", "李甘地", "人民卫生出版社", "疾病机制"),
                    new CatalogTemplate("药理学", "杨宝峰", "人民卫生出版社", "药物基础"),
                    new CatalogTemplate("医学统计学", "孙振球", "人民卫生出版社", "医学数据"),
                    new CatalogTemplate("诊断学", "陈文彬", "人民卫生出版社", "临床诊断"),
                    new CatalogTemplate("医学免疫学", "曹雪涛", "人民卫生出版社", "免疫基础"),
                    new CatalogTemplate("外科学基础", "吴在德", "人民卫生出版社", "临床实践")
            ),
            "法学", List.of(
                    new CatalogTemplate("法理学", "张文显", "高等教育出版社", "法学基础"),
                    new CatalogTemplate("民法总论", "王利明", "中国人民大学出版社", "民法体系"),
                    new CatalogTemplate("刑法学", "高铭暄", "北京大学出版社", "刑法原理"),
                    new CatalogTemplate("宪法学", "许崇德", "中国人民大学出版社", "宪制框架"),
                    new CatalogTemplate("经济法学", "史际春", "中国人民大学出版社", "市场规则"),
                    new CatalogTemplate("行政法与行政诉讼法", "姜明安", "北京大学出版社", "公法治理"),
                    new CatalogTemplate("国际法", "邵津", "北京大学出版社", "国际秩序"),
                    new CatalogTemplate("商法学", "赵旭东", "高等教育出版社", "商事规范")
            ),
            "经济管理", List.of(
                    new CatalogTemplate("微观经济学", "平狄克", "中国人民大学出版社", "个体决策"),
                    new CatalogTemplate("宏观经济学", "曼昆", "中国人民大学出版社", "宏观运行"),
                    new CatalogTemplate("管理学原理", "周三多", "高等教育出版社", "管理基础"),
                    new CatalogTemplate("会计学基础", "陈信元", "上海财经大学出版社", "财务入门"),
                    new CatalogTemplate("市场营销学", "菲利普·科特勒", "中国人民大学出版社", "营销策略"),
                    new CatalogTemplate("财务管理", "荆新", "中国人民大学出版社", "财务决策"),
                    new CatalogTemplate("组织行为学", "罗宾斯", "中国人民大学出版社", "组织行为"),
                    new CatalogTemplate("统计学原理", "贾俊平", "中国人民大学出版社", "数据分析")
            ),
            "公共课", List.of(
                    new CatalogTemplate("大学物理", "程守洙", "高等教育出版社", "理工基础"),
                    new CatalogTemplate("大学化学", "傅献彩", "高等教育出版社", "化学基础"),
                    new CatalogTemplate("工程制图基础", "邓启福", "高等教育出版社", "图学表达"),
                    new CatalogTemplate("思想道德与法治", "本书编写组", "高等教育出版社", "思政课程"),
                    new CatalogTemplate("马克思主义基本原理", "本书编写组", "高等教育出版社", "理论基础"),
                    new CatalogTemplate("中国近现代史纲要", "本书编写组", "高等教育出版社", "历史脉络"),
                    new CatalogTemplate("大学生职业发展与就业指导", "刘艳杰", "高等教育出版社", "职业规划"),
                    new CatalogTemplate("创新创业基础", "李家华", "清华大学出版社", "创新实践")
            )
    );

    private static final Map<String, Palette> PALETTES = Map.of(
            "计算机", new Palette("#0b2540", "#164a72", "#37c6ff", "#e8fbff"),
            "数学", new Palette("#33215f", "#5e43a3", "#f9c74f", "#fef7e5"),
            "英语", new Palette("#154c3d", "#23795e", "#ffd166", "#f5fff8"),
            "文学", new Palette("#6a2c3d", "#a64f6a", "#f7d9c4", "#fff4ee"),
            "医学", new Palette("#8d1f34", "#c74b63", "#ffe7ef", "#fff7fa"),
            "法学", new Palette("#3a2d1b", "#6a5434", "#d8c07a", "#fffaf0"),
            "经济管理", new Palette("#083d3b", "#0f766e", "#7ce0d3", "#eefcf9"),
            "公共课", new Palette("#1e3a5f", "#315f93", "#f28f3b", "#fff6ed")
    );

    public boolean applyCatalogDefaults(Textbook textbook) {
        if (textbook == null || textbook.getId() == null) {
            return false;
        }

        CatalogTemplate template = pickTemplate(textbook);
        boolean genericTitle = isGenericTitle(textbook.getName());
        boolean changed = false;

        if (genericTitle) {
            String normalizedName = buildTitle(template, textbook.getId());
            if (!normalizedName.equals(textbook.getName())) {
                textbook.setName(normalizedName);
                changed = true;
            }
        }

        if (genericTitle || isGenericAuthor(textbook.getAuthor())) {
            if (!template.author().equals(textbook.getAuthor())) {
                textbook.setAuthor(template.author());
                changed = true;
            }
        }

        if (genericTitle || !StringUtils.hasText(textbook.getPublisher())) {
            if (!template.publisher().equals(textbook.getPublisher())) {
                textbook.setPublisher(template.publisher());
                changed = true;
            }
        }

        String normalizedCategory = normalizeCategory(textbook.getCategory());
        if (!normalizedCategory.equals(textbook.getCategory())) {
            textbook.setCategory(normalizedCategory);
            changed = true;
        }

        if (!StringUtils.hasText(textbook.getDescription()) || genericTitle) {
            String description = buildDescription(textbook, template);
            if (!description.equals(textbook.getDescription())) {
                textbook.setDescription(description);
                changed = true;
            }
        }

        if (!StringUtils.hasText(textbook.getCoverImage())) {
            textbook.setCoverImage(buildCoverPath(textbook.getId()));
            changed = true;
        }

        if (changed) {
            textbook.setUpdateTime(LocalDateTime.now());
        }
        return changed;
    }

    public String buildCoverPath(Long textbookId) {
        return textbookId == null ? "/images/textbooks/default.svg" : "/images/textbooks/" + textbookId + ".svg";
    }

    public String buildCoverSvg(Textbook textbook) {
        CatalogTemplate template = pickTemplate(textbook);
        String category = normalizeCategory(textbook != null ? textbook.getCategory() : null);
        Palette palette = PALETTES.getOrDefault(category, PALETTES.get(DEFAULT_CATEGORY));
        String title = StringUtils.hasText(textbook != null ? textbook.getName() : null)
                ? textbook.getName().trim()
                : buildTitle(template, textbook != null ? textbook.getId() : 1L);
        String author = StringUtils.hasText(textbook != null ? textbook.getAuthor() : null)
                ? textbook.getAuthor().trim()
                : template.author();
        List<String> lines = splitTitle(title, 10);

        StringBuilder textBlock = new StringBuilder();
        int y = 288;
        for (String line : lines) {
            textBlock.append("<text x='72' y='").append(y).append("' font-size='54' font-weight='800'")
                    .append(" fill='").append(palette.light()).append("' font-family='Noto Sans SC, Microsoft YaHei, sans-serif'>")
                    .append(escape(line)).append("</text>");
            y += 72;
        }

        return """
                <svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 720 1020' role='img' aria-label='textbook cover'>
                  <defs>
                    <linearGradient id='bg' x1='0%%' x2='100%%' y1='0%%' y2='100%%'>
                      <stop offset='0%%' stop-color='%s'/>
                      <stop offset='100%%' stop-color='%s'/>
                    </linearGradient>
                    <linearGradient id='bar' x1='0%%' x2='100%%' y1='0%%' y2='0%%'>
                      <stop offset='0%%' stop-color='%s'/>
                      <stop offset='100%%' stop-color='%s'/>
                    </linearGradient>
                  </defs>
                  <rect width='720' height='1020' rx='46' fill='url(#bg)'/>
                  <rect x='48' y='46' width='624' height='928' rx='34' fill='rgba(255,255,255,0.06)' stroke='rgba(255,255,255,0.16)'/>
                  <circle cx='584' cy='170' r='124' fill='rgba(255,255,255,0.08)'/>
                  <circle cx='612' cy='210' r='54' fill='rgba(255,255,255,0.18)'/>
                  <rect x='72' y='92' width='180' height='42' rx='21' fill='url(#bar)'/>
                  <text x='102' y='120' font-size='22' font-weight='700' fill='%s' font-family='Manrope, Arial, sans-serif'>%s</text>
                  %s
                  <text x='72' y='760' font-size='28' font-weight='600' fill='rgba(255,255,255,0.86)' font-family='Noto Sans SC, Microsoft YaHei, sans-serif'>%s</text>
                  <text x='72' y='836' font-size='22' font-weight='700' fill='%s' font-family='Manrope, Arial, sans-serif'>CAMPUS TEXTBOOK</text>
                  <path d='M72 872H648' stroke='rgba(255,255,255,0.18)' stroke-width='2'/>
                  <text x='72' y='922' font-size='24' fill='rgba(255,255,255,0.72)' font-family='Noto Sans SC, Microsoft YaHei, sans-serif'>%s</text>
                  <text x='72' y='960' font-size='20' fill='rgba(255,255,255,0.56)' font-family='Manrope, Arial, sans-serif'>Edition %d</text>
                </svg>
                """.formatted(
                palette.primary(),
                palette.secondary(),
                palette.accent(),
                palette.light(),
                palette.primary(),
                escape(category),
                textBlock,
                escape(author),
                palette.accent(),
                escape(template.tagline()),
                editionFor(textbook != null ? textbook.getId() : 1L)
        );
    }

    private CatalogTemplate pickTemplate(Textbook textbook) {
        String category = normalizeCategory(textbook != null ? textbook.getCategory() : null);
        List<CatalogTemplate> templates = CATALOG.getOrDefault(category, CATALOG.get(DEFAULT_CATEGORY));
        long id = textbook != null && textbook.getId() != null ? textbook.getId() : 1L;
        int index = Math.floorMod((int) (id - 1), templates.size());
        return templates.get(index);
    }

    private String normalizeCategory(String category) {
        if (!StringUtils.hasText(category)) {
            return DEFAULT_CATEGORY;
        }
        String normalized = category.trim();
        return CATALOG.containsKey(normalized) ? normalized : DEFAULT_CATEGORY;
    }

    private String buildTitle(CatalogTemplate template, Long id) {
        return template.title() + "（第" + editionFor(id) + "版）";
    }

    private int editionFor(Long id) {
        return 2 + Math.floorMod((int) ((id == null ? 1 : id) - 1), 4);
    }

    private String buildDescription(Textbook textbook, CatalogTemplate template) {
        String condition = StringUtils.hasText(textbook.getCondition()) ? textbook.getCondition().trim() : "九成新";
        String category = normalizeCategory(textbook.getCategory());
        return "适合 " + category + " 相关课程使用，版本清晰、排版完整，当前为" + condition +
                "，适合课堂学习、期末复习和考前整理。支持校内自提或当面验书。";
    }

    private boolean isGenericTitle(String name) {
        return !StringUtils.hasText(name) || name.trim().matches("标准教材-\\d+");
    }

    private boolean isGenericAuthor(String author) {
        return !StringUtils.hasText(author) || author.trim().matches("作者\\d+");
    }

    private List<String> splitTitle(String title, int maxCharsPerLine) {
        String normalized = title.replace("（", "(").replace("）", ")");
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < normalized.length(); i++) {
            current.append(normalized.charAt(i));
            if (current.length() >= maxCharsPerLine || i == normalized.length() - 1) {
                lines.add(current.toString().replace("(", "（").replace(")", "）"));
                current = new StringBuilder();
                if (lines.size() == 3) {
                    break;
                }
            }
        }
        return lines;
    }

    private String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private record CatalogTemplate(String title, String author, String publisher, String tagline) {
    }

    private record Palette(String primary, String secondary, String accent, String light) {
    }
}
