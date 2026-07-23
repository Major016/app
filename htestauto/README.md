## Quick Start
1 . add -Dspring.profiles.active=local as boot param

2 . run it

## 常用组件说明
springboot应用必备的组件全家桶，含mvc-starter、feign-starter、registryplus-starter、sysconfig-starter、vault-starter、traceplus-starter等公共组件
```
        <dependency>
            <groupId>cn.caijiajia</groupId>
            <artifactId>springboot-service-dependencies</artifactId>
            <type>pom</type>
        </dependency>
```
### 消息中间件
* rabbitmq-starter 
* kafka-starter