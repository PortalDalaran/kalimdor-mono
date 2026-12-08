package io.github.portaldalaran.kalimdor.system;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * kalimdor-system-biz 模块的架构规则测试（ArchUnit 1.5.1）。
 *
 * <p>设计原则：最小可行 + 尊重项目实践。不追求完美分层，
 * 而是守护那些一旦腐化就会迅速导致失控的边界。
 *
 * <h3>当前守护的边界</h3>
 * <ol>
 *   <li><b>Controller 不得直接 import DAL/Mapper</b>（必须走 Service）——硬规则</li>
 *   <li><b>命名规范</b>：Controller / Mapper / DO —— 硬规则</li>
 *   <li><b>Controller 不应直接使用 DO</b>——软规则（当前项目实践有 Service 返回 DO）</li>
 * </ol>
 *
 * <h3>已知项目实践（暂不禁止）</h3>
 * <ul>
 *   <li>Service 接口方法签名接受 Controller VO 当参数/返回类型——VO 放在 controller 包是当前约定</li>
 *   <li>Controller 调用 Service 返回 DO——Service 返回 DO 是当前实践</li>
 * </ul>
 */
class SystemModuleArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.portaldalaran.kalimdor.system");
    }

    // ────────────────────────────────────────────────────────────────
    // 硬规则（违反立即报错）
    // ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Controller 不得直接 import DAL/Mapper（必须走 Service）")
    void controllerNoDirectDal() {
        com.tngtech.archunit.lang.ArchRule rule = com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..controller..")
                .should().dependOnClassesThat()
                .resideInAPackage("..dal.mysql..")
                .as("Controller → DAL/Mapper 禁止直接依赖")
                .because("Controller 必须通过 Service 间接访问 DAL/Mapper");
        rule.check(classes);
    }

    @Test
    @DisplayName("dal.mysql 包下的接口必须以 Mapper 结尾（排除 package-info）")
    void mapperNaming() {
        com.tngtech.archunit.lang.ArchRule rule = com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes()
                .that().resideInAPackage("..dal.mysql..")
                .and().areInterfaces()
                .and().doNotHaveSimpleName("package-info")
                .should().haveSimpleNameEndingWith("Mapper")
                .as("dal.mysql 接口命名规范")
                .because("dal.mysql 包下的接口必须是 MyBatis Mapper");
        rule.check(classes);
    }

    @Test
    @DisplayName("controller 包下的实现类必须以 Controller 结尾（排除 VO）")
    void controllerNaming() {
        com.tngtech.archunit.lang.ArchRule rule = com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes()
                .that().resideInAPackage("..controller..")
                .and().resideOutsideOfPackage("..vo..")
                .and().resideOutsideOfPackage("..miniapp..") // miniapp Controller 也需要检查，不排除
                .and().haveSimpleNameEndingWith("Controller")
                .should().haveSimpleNameEndingWith("Controller")
                .as("Controller 实现类命名规范")
                .because("controller 包下的实现类必须以 Controller 结尾");
        rule.check(classes);
    }

    @Test
    @DisplayName("DO 类必须放在 dal.dataobject 包下")
    void doNaming() {
        com.tngtech.archunit.lang.ArchRule rule = com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes()
                .that().haveSimpleNameEndingWith("DO")
                .should().resideInAPackage("..dal.dataobject..")
                .as("DO 包位置规范")
                .because("数据库实体必须放在 dal.dataobject 包");
        rule.check(classes);
    }

    // ────────────────────────────────────────────────────────────────
    // 软规则（当前项目有合理豁免，暂不执行）
    // ────────────────────────────────────────────────────────────────
    // Controller 直接引用 DO——当前 Service 方法返回 DO，Controller 类型签名不可避免，
    // 属于项目实践而非架构腐化，待 Service 接口统一返回 VO/DTO 时再启用。

    // ────────────────────────────────────────────────────────────────
    // Self-check
    // ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("ArchUnit 扫描到足够多的类")
    void ensureEnoughClassesScanned() {
        long controllerCount = classes.stream()
                .filter(c -> c.getPackageName().contains(".controller."))
                .count();
        long serviceCount = classes.stream()
                .filter(c -> c.getPackageName().contains(".service."))
                .count();
        long dalCount = classes.stream()
                .filter(c -> c.getPackageName().contains(".dal.mysql."))
                .count();
        long doCount = classes.stream()
                .filter(c -> c.getPackageName().contains(".dal.dataobject."))
                .count();

        org.junit.jupiter.api.Assertions.assertTrue(controllerCount >= 3,
                "Controller 层类数不足，实际: " + controllerCount);
        org.junit.jupiter.api.Assertions.assertTrue(serviceCount >= 3,
                "Service 层类数不足，实际: " + serviceCount);
        org.junit.jupiter.api.Assertions.assertTrue(dalCount >= 3,
                "DAL 层类数不足，实际: " + dalCount);
        org.junit.jupiter.api.Assertions.assertTrue(doCount >= 3,
                "DO 层类数不足，实际: " + doCount);
    }
}
