package com.demo.bankdiscount.doc;

import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TableRowAlign;
import org.apache.poi.xwpf.usermodel.UnderlinePatterns;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class OpenClawDocGenerator {

    private static final String FONT_CN = "Microsoft YaHei";
    private static final String FONT_EN = "Calibri";
    private static final String FONT_CODE = "Consolas";

    public static void main(String[] args) throws Exception {
        Path root = Paths.get("").toAbsolutePath();
        Path output = root.resolve(Paths.get("output", "doc", "基于OpenClaw完成立减金项目示例完整流程.docx"));
        Files.createDirectories(output.getParent());

        try (XWPFDocument document = new XWPFDocument()) {
            configurePage(document);
            buildDocument(document, root);
            try (OutputStream out = Files.newOutputStream(output)) {
                document.write(out);
            }
        }

        System.out.println("DOCX generated: " + output);
    }

    private static void buildDocument(XWPFDocument document, Path root) throws Exception {
        addCover(document);
        addHeading(document, "1. 项目目标与背景", 1);
        addParagraph(document, "本文档基于当前仓库中已经落地的需求文档、数据库脚本、Spring Boot 后端、Vue 演示台和业务素材，整理一份适合汇报、答辩和项目交接的正式说明文档。核心目的不是介绍 OpenClaw 的商业能力，而是说明如何借助 AI 协作工具，把一个银行立减金 Demo 以最短路径做成可演示、可复现、可扩展的项目。", false);
        addParagraph(document, "项目聚焦的业务闭环为：活动配置 -> 用户领券 -> 订单创建 -> 模拟支付 -> 立减金核销 -> 模拟退款 -> 返券或归档。当前版本故意控制范围，不接真实支付渠道，不做复杂风控、审批、对账和分布式事务。", false);
        addBulletList(document, List.of(
                "业务对象最少化：活动、用户券、订单三类核心对象。",
                "技术栈最少化：Spring Boot + MyBatis + MySQL + Vue 演示前端。",
                "演示链路完整化：不仅覆盖领券和支付，还覆盖退款返券/归档。"
        ));
        addImageIfExists(document, root.resolve("建行立减金活动页面.png"), "图 1 业务参考：建行立减金活动示意", 430);
        addImageIfExists(document, root.resolve("微信支付立减金.png"), "图 2 业务参考：微信支付立减金示意", 300);

        addHeading(document, "2. 当前项目交付范围", 1);
        addParagraph(document, "当前仓库已经不仅仅是一个概念方案，而是具备完整落地材料的可运行 Demo。建议在汇报时明确说明：需求、设计、代码、前端和演示数据都已经具备。", false);
        addTable(document,
                new String[]{"类别", "说明", "仓库位置"},
                new String[][]{
                        {"需求分析", "业务背景、范围和主流程", "docs/01-银行立减金需求分析.md"},
                        {"最小 Demo 需求", "管理端、用户端、支付、退款边界", "docs/04-银行立减金最小Demo需求文档.md"},
                        {"模块划分", "活动管理、用户优惠券、交易三模块", "docs/05-银行立减金模块划分文档.md"},
                        {"接口设计", "管理端、用户端、交易模块 API", "docs/08-银行立减金接口设计文档.md"},
                        {"数据库脚本", "活动表、用户券表、订单表", "src/main/resources/sql/schema.sql"},
                        {"初始化数据", "演示活动、演示券、演示订单", "src/main/resources/sql/init-data.sql"},
                        {"后端实现", "Spring Boot + MyBatis 服务", "src/main/java/com/demo/bankdiscount"},
                        {"前端演示台", "Vue 用户端/管理端一体页面", "frontend/src/App.vue"},
                        {"项目说明", "启动、接口入口、前端入口", "README.md"}
                });
        addParagraph(document, "与部分前期草稿不同，当前代码实现以仓库实际状态为准：活动状态是 ENABLED / DISABLED，券状态是 UNUSED / USED / EXPIRED，订单状态是 PENDING_PAY / PAID / REFUNDED / CANCELED；创建订单阶段不引入独立的 LOCKED 状态。", true);

        addHeading(document, "3. 借助 OpenClaw 的推荐实施方法", 1);
        addParagraph(document, "如果从零开始做这个项目，建议把 OpenClaw 的使用过程拆成 7 轮，每一轮都只让模型处理一个清晰问题，避免一次性要求 AI 输出过量内容。下面给出建议的执行顺序、目标和可直接使用的提示语模板。", false);
        addProcessSection(document,
                "3.1 第一轮：业务需求澄清",
                "目标是先说清楚做什么、不做什么、为什么现在只做最小闭环。",
                "请帮我设计一个银行立减金最小 Demo。要求覆盖活动创建、用户领券、订单支付、退款返券主流程。技术栈使用 Spring Boot + MyBatis + MySQL，前端可以是简单 H5。请先输出需求分析文档，明确本期范围、非范围、核心规则、状态流转和异常场景。",
                List.of("输出业务背景、范围边界、角色定义、核心规则、状态流转、异常场景。", "本仓库对应产物：docs/01-银行立减金需求分析.md、docs/04-银行立减金最小Demo需求文档.md。"));
        addProcessSection(document,
                "3.2 第二轮：模块拆解",
                "目标是把需求文档收敛成开发可执行的模块边界。",
                "基于当前需求文档，把系统拆成最小可落地模块。要求模块少而清晰，不要平台化过度设计。请给出每个模块的职责、输入输出和依赖关系。",
                List.of("推荐拆成活动管理、用户优惠券、交易三模块。", "本仓库对应产物：docs/05-银行立减金模块划分文档.md。"));
        addProcessSection(document,
                "3.3 第三轮：数据库和实体设计",
                "目标是把业务对象沉到表结构和状态字段。",
                "请基于最小 Demo 方案，设计数据库表结构。至少包含活动表、用户券表、订单表。给出字段、主键、索引建议、状态字段和时间字段。",
                List.of("优先保证表少且含义明确。", "本仓库对应产物：schema.sql 与三个实体类。"));
        addProcessSection(document,
                "3.4 第四轮：接口设计",
                "目标是先把 API 讲清楚，再进入编码。",
                "请为立减金 Demo 设计 RESTful API。要求区分管理端接口和用户端接口，统一 JSON 返回结构。接口覆盖活动、领券、我的券、历史券、创建订单、支付、退款和记录查询。",
                List.of("先有接口文档，再让 OpenClaw 生成 controller/service，会显著降低返工。", "本仓库对应产物：docs/08-银行立减金接口设计文档.md。"));
        addProcessSection(document,
                "3.5 第五轮：后端代码实现",
                "目标是让 OpenClaw 直接落代码，但控制生成范围。",
                "请基于前面的需求文档、表结构和接口设计，生成 Spring Boot 代码。要求使用 MyBatis，不要引入复杂中间件。请按 controller、service、mapper、entity、dto 分层。需要包含统一返回体、统一异常处理、活动创建、领券、下单、支付、退款能力。",
                List.of("生成结果要与需求和接口文档逐项对齐。", "本仓库对应产物：controller、service、mapper、entity、dto、common 等目录。"));
        addProcessSection(document,
                "3.6 第六轮：前端演示台生成",
                "目标是补一个足够直观的演示页面，而不是完整商城。",
                "请基于现有后端接口生成一个 Vue 演示台。要求同时支持用户端和管理端切换，重点展示活动列表、领券、下单、支付、退款、领取记录和使用记录。页面风格偏银行活动展示，不要做成普通后台表单页。",
                List.of("本仓库当前的前端页面已覆盖用户端和管理端双视角。", "核心文件：frontend/src/App.vue、frontend/src/api.js。"));
        addProcessSection(document,
                "3.7 第七轮：联调、验收和文档沉淀",
                "目标是在最后一轮沉淀 README、演示脚本和正式汇报材料。",
                "请基于当前仓库整理一份完整交付文档。需要说明启动步骤、数据库初始化、接口入口、前端入口、演示顺序、关键规则和后续优化建议。同时输出一份适合汇报的正式说明文档。",
                List.of("最后一轮不再追求新增很多代码，而是追求交付可复述、可复现。", "本次 Word 文档就是这一轮的产物。"));

        addHeading(document, "4. 当前项目的完整落地流程", 1);
        addHeading(document, "4.1 需求分析", 2);
        addParagraph(document, "项目首先通过需求分析把范围收敛为一个最小可落地 Demo，只保留活动配置、领券、下单、支付、退款返券这条主链路。这个收敛动作非常关键，因为它决定了后续实现可以使用单体应用和最少表结构完成。", false);
        addNumberList(document, List.of(
                "管理员创建活动。",
                "用户查看可领取活动并领取立减金。",
                "用户选择一张券创建订单。",
                "用户模拟支付成功，系统核销立减金。",
                "用户模拟退款成功，系统按是否过期执行返券或归档。"
        ));

        addHeading(document, "4.2 模块划分", 2);
        addTable(document,
                new String[]{"模块", "主要职责"},
                new String[][]{
                        {"活动管理模块", "创建活动、查询活动、查看领取记录、查看使用记录"},
                        {"用户优惠券模块", "可领取活动展示、领券、我的券、历史券"},
                        {"交易模块", "下单、支付、退款、金额计算、银行匹配校验"}
                });

        addHeading(document, "4.3 数据库设计", 2);
        addParagraph(document, "当前数据库只保留 3 张核心表，符合最小 Demo 的建设目标。", false);
        addTable(document,
                new String[]{"表名", "用途", "关键字段"},
                new String[][]{
                        {"discount_activity", "存储活动配置", "activity_name、bank_name、discount_amount、threshold_amount、remain_stock、per_user_limit、start_time、end_time、status"},
                        {"user_coupon", "记录用户持券和状态", "user_id、activity_id、status、received_at、expire_time"},
                        {"trade_order", "记录下单、支付、退款信息", "order_no、user_id、coupon_id、pay_bank_name、origin_amount、discount_amount、pay_amount、status、pay_time、refund_time"}
                });

        addHeading(document, "4.4 接口设计", 2);
        addTable(document,
                new String[]{"分组", "方法", "路径", "说明"},
                new String[][]{
                        {"管理端", "POST", "/api/admin/activities", "创建活动"},
                        {"管理端", "GET", "/api/admin/activities", "查询活动列表"},
                        {"管理端", "GET", "/api/admin/coupons/receives", "查询领取记录"},
                        {"管理端", "GET", "/api/admin/orders/uses", "查询使用记录"},
                        {"用户端", "GET", "/api/activities/available", "查询可领取活动"},
                        {"用户端", "POST", "/api/coupons/receive", "领取立减金"},
                        {"用户端", "GET", "/api/coupons/my", "查询我的券"},
                        {"用户端", "GET", "/api/coupons/history", "查询历史券"},
                        {"用户端", "POST", "/api/orders", "创建订单"},
                        {"用户端", "POST", "/api/orders/{orderNo}/pay", "模拟支付成功"},
                        {"用户端", "POST", "/api/orders/{orderNo}/refund", "模拟退款成功"},
                        {"用户端", "GET", "/api/orders/{orderNo}", "查询订单详情"}
                });
        addCodeBlock(document, "X-User-Id: userA\n\n统一返回：\n{\n  \"code\": 200,\n  \"message\": \"success\",\n  \"data\": {}\n}");

        addHeading(document, "4.5 后端核心实现", 2);
        addParagraph(document, "仓库中的核心逻辑分别落在 CampaignServiceImpl、DiscountServiceImpl 和 OrderServiceImpl 中。为了保证文档与代码一致，下面只描述当前版本真实生效的逻辑。", false);
        addBulletList(document, List.of(
                "领券：校验活动存在、活动启用、活动有效期、限领次数、库存，然后扣减库存并新增用户券。",
                "下单：校验券归属、券状态、是否过期、订单金额门槛、支付银行一致性，然后创建 PENDING_PAY 订单。",
                "支付：校验订单状态，若存在券则再次校验券可用性，再将券从 UNUSED 改为 USED，同时把订单改为 PAID。",
                "退款：校验订单必须为 PAID，当前版本只支持全额退款；若订单使用过券，则在退款时按是否过期把券改回 UNUSED 或改为 EXPIRED。"
        ));
        addParagraph(document, "需要特别说明的是：当前代码没有 LOCKED 状态，也没有下单即锁券的机制。这是为了保持 Demo 简洁而做的取舍。如果未来接入真实支付，优先补充锁券、超时取消和释放机制。", true);

        addHeading(document, "4.6 前端演示台", 2);
        addParagraph(document, "前端使用 Vue + Vite 构建，页面集中在 frontend/src/App.vue。它不是完整商城，而是一个以演示效率为目标的双工作台页面。", false);
        addTable(document,
                new String[]{"页面视角", "当前覆盖内容"},
                new String[][]{
                        {"用户端", "可领取活动、活动详情、我的立减金、下单与支付、历史优惠券、订单流水"},
                        {"管理端", "创建活动、活动列表、领取记录查询、使用记录查询"}
                });
        addParagraph(document, "前端的最大价值是把接口调用变成可视化流程，方便在答辩、演示和业务沟通中解释状态变化。", false);

        addHeading(document, "5. 端到端演示步骤", 1);
        addHeading(document, "5.1 启动准备", 2);
        addCodeBlock(document, "CREATE DATABASE bank_discount_demo DEFAULT CHARACTER SET utf8mb4;\n\n执行：src/main/resources/sql/schema.sql\n执行：src/main/resources/sql/init-data.sql\n\n后端启动：\nmvn spring-boot:run\n\n前端启动：\ncd frontend\nnpm run dev");
        addBulletList(document, List.of(
                "Knife4j 入口：http://localhost:8080/doc.html",
                "Swagger UI 入口：http://localhost:8080/swagger-ui.html",
                "前端 H5 入口：http://localhost:5173"
        ));
        addHeading(document, "5.2 推荐演示顺序", 2);
        addTable(document,
                new String[]{"步骤", "操作", "预期结果"},
                new String[][]{
                        {"1", "查看活动", "用户端展示可领取活动、所属银行、门槛和库存"},
                        {"2", "领取立减金", "我的立减金中新增一张 UNUSED 状态券"},
                        {"3", "创建订单", "订单创建成功，状态为 PENDING_PAY"},
                        {"4", "模拟支付成功", "订单状态变为 PAID，券状态变为 USED"},
                        {"5", "模拟退款成功", "订单状态变为 REFUNDED，券根据是否过期恢复 UNUSED 或改为 EXPIRED"},
                        {"6", "管理端核对", "领取记录和使用记录与前台操作一致"}
                });
        addCodeBlock(document, "领券示例：\nPOST /api/coupons/receive\n{\n  \"activityId\": 2\n}\n\n下单示例：\nPOST /api/orders\n{\n  \"couponId\": 2,\n  \"originAmount\": 10.01,\n  \"payBankName\": \"招商银行\"\n}");

        addHeading(document, "6. 关键业务规则与状态说明", 1);
        addTable(document,
                new String[]{"对象", "状态", "说明"},
                new String[][]{
                        {"活动", "ENABLED / DISABLED", "控制活动是否允许领取"},
                        {"券", "UNUSED / USED / EXPIRED", "当前 Demo 中不引入 LOCKED 状态"},
                        {"订单", "PENDING_PAY / PAID / REFUNDED / CANCELED", "覆盖下单、支付、退款和取消"}
                });
        addBulletList(document, List.of(
                "领券规则：活动必须启用、在有效期内、库存充足且未超过每人限领次数。",
                "用券规则：券必须属于当前用户、处于 UNUSED 状态、未过期、满足订单门槛，且支付银行必须匹配。",
                "支付规则：只有 PENDING_PAY 状态订单允许支付，支付成功后订单改为 PAID，券改为 USED。",
                "退款规则：只有 PAID 状态订单允许退款；退款时如果券未过期则恢复 UNUSED，否则改为 EXPIRED。"
        ));

        addHeading(document, "7. 汇报时需要主动说明的实现取舍", 1);
        addParagraph(document, "为了保证文档表达更像真实工程项目，建议在汇报时主动说明当前版本的取舍，而不是把早期方案和当前代码混在一起。", false);
        addBulletList(document, List.of(
                "当前代码没有 LOCKED 状态，下单阶段只做校验，不做锁券。",
                "当前版本没有真实支付渠道，支付和退款都是模拟成功。",
                "当前版本没有消息队列、分布式事务和支付补偿机制。",
                "当前版本没有完整权限体系，也没有复杂运营报表。"
        ));
        addParagraph(document, "这些取舍并不代表设计有问题，而是最小 Demo 项目为了保证可落地、可演示、可复现而做的边界控制。", true);

        addHeading(document, "8. 后续优化建议", 1);
        addBulletList(document, List.of(
                "第一优先级：增加 LOCKED 状态、订单超时取消和券释放能力。",
                "第二优先级：补充更严格的并发控制，为 user_coupon 增加更强约束。",
                "第三优先级：支持部分退款、更多历史券查询维度和更细的活动状态展示。",
                "第四优先级：接入真实支付渠道、通知补偿、风控和报表能力。"
        ));

        addHeading(document, "9. 结论", 1);
        addParagraph(document, "基于 OpenClaw 完成立减金项目示例的关键，不是让 AI 一次性生成一大堆代码，而是把整个实施过程拆成需求分析、模块划分、表结构、接口设计、后端实现、前端演示、联调验收七个阶段，并且让每个阶段都有明确输入和明确产出。", false);
        addParagraph(document, "当前仓库已经形成一个比较完整的最小闭环成果：有业务需求文档、有模块和接口设计文档、有数据库脚本、有 Spring Boot 后端实现、有 Vue 演示前端，还有初始化数据和可复现的演示流程。因此，它已经具备作为 OpenClaw 辅助开发案例进行展示的条件。", false);
    }

    private static void addCover(XWPFDocument document) {
        XWPFParagraph title = document.createParagraph();
        title.setAlignment(ParagraphAlignment.CENTER);
        title.setSpacingBefore(2400);
        title.setSpacingAfter(360);
        XWPFRun titleRun = title.createRun();
        titleRun.setText("基于 OpenClaw 完成立减金项目示例完整流程");
        titleRun.setBold(true);
        titleRun.setFontFamily(FONT_CN);
        titleRun.setFontSize(20);

        XWPFParagraph sub = document.createParagraph();
        sub.setAlignment(ParagraphAlignment.CENTER);
        sub.setSpacingAfter(200);
        XWPFRun subRun = sub.createRun();
        subRun.setText("Bank Discount Demo Delivery Document");
        subRun.setFontFamily(FONT_EN);
        subRun.setFontSize(12);
        subRun.setColor("666666");

        XWPFParagraph meta = document.createParagraph();
        meta.setAlignment(ParagraphAlignment.CENTER);
        meta.setSpacingBefore(1200);
        meta.setSpacingAfter(4000);
        XWPFRun metaRun = meta.createRun();
        metaRun.setText("版本：V1.0    日期：2026-03-28");
        metaRun.setFontFamily(FONT_CN);
        metaRun.setFontSize(11);

        XWPFParagraph intro = document.createParagraph();
        intro.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun introRun = intro.createRun();
        introRun.setText("适用于课程汇报、项目答辩、团队交接和 OpenClaw 辅助开发案例展示");
        introRun.setFontFamily(FONT_CN);
        introRun.setFontSize(11);
        introRun.setColor("444444");
        introRun.addBreak(BreakType.PAGE);
    }

    private static void configurePage(XWPFDocument document) {
        CTSectPr sectPr = document.getDocument().getBody().isSetSectPr()
                ? document.getDocument().getBody().getSectPr()
                : document.getDocument().getBody().addNewSectPr();
        CTPageSz pageSz = sectPr.isSetPgSz() ? sectPr.getPgSz() : sectPr.addNewPgSz();
        pageSz.setW(BigInteger.valueOf(11906));
        pageSz.setH(BigInteger.valueOf(16838));
        pageSz.setOrient(STPageOrientation.PORTRAIT);
        CTPageMar mar = sectPr.isSetPgMar() ? sectPr.getPgMar() : sectPr.addNewPgMar();
        mar.setTop(BigInteger.valueOf(1440));
        mar.setRight(BigInteger.valueOf(1200));
        mar.setBottom(BigInteger.valueOf(1440));
        mar.setLeft(BigInteger.valueOf(1200));
    }

    private static void addProcessSection(XWPFDocument document, String title, String objective, String prompt, List<String> notes) {
        addHeading(document, title, 2);
        addParagraph(document, objective, false);
        addCodeBlock(document, prompt);
        addBulletList(document, notes);
    }

    private static void addHeading(XWPFDocument document, String text, int level) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingBefore(level == 1 ? 260 : 180);
        paragraph.setSpacingAfter(80);
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setBold(true);
        run.setFontFamily(FONT_CN);
        run.setFontSize(level == 1 ? 15 : 13);
        if (level == 1) {
            run.setUnderline(UnderlinePatterns.SINGLE);
        }
    }

    private static void addParagraph(XWPFDocument document, String text, boolean emphasized) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingAfter(100);
        paragraph.setFirstLineIndent(420);
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setFontFamily(FONT_CN);
        run.setFontSize(11);
        if (emphasized) {
            run.setBold(true);
            run.setColor("8A1F11");
        }
    }

    private static void addBulletList(XWPFDocument document, List<String> items) {
        for (String item : items) {
            XWPFParagraph paragraph = document.createParagraph();
            paragraph.setSpacingAfter(60);
            paragraph.setIndentationLeft(420);
            XWPFRun run = paragraph.createRun();
            run.setText("• " + item);
            run.setFontFamily(FONT_CN);
            run.setFontSize(11);
        }
    }

    private static void addNumberList(XWPFDocument document, List<String> items) {
        for (int i = 0; i < items.size(); i++) {
            XWPFParagraph paragraph = document.createParagraph();
            paragraph.setSpacingAfter(60);
            paragraph.setIndentationLeft(420);
            XWPFRun run = paragraph.createRun();
            run.setText((i + 1) + ". " + items.get(i));
            run.setFontFamily(FONT_CN);
            run.setFontSize(11);
        }
    }

    private static void addCodeBlock(XWPFDocument document, String code) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingBefore(40);
        paragraph.setSpacingAfter(140);
        paragraph.setBorderTop(org.apache.poi.xwpf.usermodel.Borders.SINGLE);
        paragraph.setBorderBottom(org.apache.poi.xwpf.usermodel.Borders.SINGLE);
        paragraph.setBorderLeft(org.apache.poi.xwpf.usermodel.Borders.SINGLE);
        paragraph.setBorderRight(org.apache.poi.xwpf.usermodel.Borders.SINGLE);
        XWPFRun run = paragraph.createRun();
        for (String line : code.split("\\n", -1)) {
            run.setText(line);
            run.addBreak();
        }
        run.setFontFamily(FONT_CODE);
        run.setFontSize(10);
        run.setColor("333333");
    }

    private static void addTable(XWPFDocument document, String[] headers, String[][] rows) {
        XWPFTable table = document.createTable(rows.length + 1, headers.length);
        table.setWidth("100%");
        table.setTableAlignment(TableRowAlign.CENTER);
        XWPFTableRow headerRow = table.getRow(0);
        for (int i = 0; i < headers.length; i++) {
            setCell(headerRow.getCell(i), headers[i], true);
        }
        for (int i = 0; i < rows.length; i++) {
            XWPFTableRow row = table.getRow(i + 1);
            for (int j = 0; j < headers.length; j++) {
                setCell(row.getCell(j), rows[i][j], false);
            }
        }
        XWPFParagraph space = document.createParagraph();
        space.setSpacingAfter(120);
    }

    private static void setCell(XWPFTableCell cell, String text, boolean header) {
        cell.removeParagraph(0);
        XWPFParagraph paragraph = cell.addParagraph();
        paragraph.setSpacingAfter(40);
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setFontFamily(FONT_CN);
        run.setFontSize(10);
        run.setBold(header);
        if (header) {
            run.setColor("1F1F1F");
            cell.setColor("D9E2F3");
        }
    }

    private static void addImageIfExists(XWPFDocument document, Path imagePath, String caption, int widthPx) throws Exception {
        if (!Files.exists(imagePath)) {
            return;
        }
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        paragraph.setSpacingBefore(120);
        paragraph.setSpacingAfter(60);
        XWPFRun run = paragraph.createRun();
        try (InputStream inputStream = Files.newInputStream(imagePath)) {
            int pictureType = detectPictureType(imagePath);
            run.addPicture(inputStream, pictureType, imagePath.getFileName().toString(), Units.pixelToEMU(widthPx), Units.pixelToEMU((int) (widthPx * 0.62)));
        }
        XWPFParagraph captionParagraph = document.createParagraph();
        captionParagraph.setAlignment(ParagraphAlignment.CENTER);
        captionParagraph.setSpacingAfter(120);
        XWPFRun captionRun = captionParagraph.createRun();
        captionRun.setText(caption);
        captionRun.setFontFamily(FONT_CN);
        captionRun.setFontSize(10);
        captionRun.setColor("666666");
    }

    private static int detectPictureType(Path imagePath) {
        String name = imagePath.getFileName().toString().toLowerCase();
        if (name.endsWith(".png")) {
            return XWPFDocument.PICTURE_TYPE_PNG;
        }
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return XWPFDocument.PICTURE_TYPE_JPEG;
        }
        throw new IllegalArgumentException("Unsupported image: " + imagePath);
    }
}
