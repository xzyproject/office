package com.manufacturing.office;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 后端启动入口。
 * 运行这个 main 方法后，Spring Boot 会启动内置 Web 服务并加载 controller、service、mapper 等组件。
 */
@SpringBootApplication
// 扫描 MyBatis Mapper 接口，让这些接口可以被注入到 Service 中访问数据库。
@MapperScan("com.manufacturing.office.mapper")
// 开启 @Transactional 事务支持，保证领用审批、库存扣减等多步数据库操作要么全部成功，要么全部回滚。
@EnableTransactionManagement
public class OfficeSupplyApiApplication {

  public static void main(String[] args) {
    SpringApplication.run(OfficeSupplyApiApplication.class, args);
  }
}
