package cn.geekcity.xiot.device.web.operation;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

//@OpenAPIDefinition(
//        info = @Info(
//                title = "系统设置",
//                version = "0.7.0",
//                description = "系统设置接口",
//                termsOfService = "Terms of service",
//                license = @License(name = "Apache 2.0", url = "http://foo.bar"),
//                contact = @Contact(url = "http://gigantic-server.com", name = "Fred", email = "Fred@gigagantic-server.com")
//        ),
//        security = {
//                @SecurityRequirement(name = "aaa", scopes = {"a", "b"}),
//                @SecurityRequirement(name = "bbb", scopes = {"x", "y"}),
//        },
//        servers = {
//                @Server(
//                        description = "server 1",
//                        url = "/",
//                        variables = {
//                                @ServerVariable(name = "var1", description = "var 1", defaultValue = "1", allowableValues = {"1", "2"}),
//                                @ServerVariable(name = "var2", description = "var 2", defaultValue = "1", allowableValues = {"1", "2"})
//                        }),
//                @Server(
//                        description = "server 2",
//                        url = "http://foo",
//                        variables = {
//                                @ServerVariable(name = "var1", description = "var 1", defaultValue = "1", allowableValues = {"1", "2"}),
//                                @ServerVariable(name = "var2", description = "var 2", defaultValue = "1", allowableValues = {"1", "2"})
//                        })
//        }
//)
@OpenAPIDefinition(
        info = @Info(
                title = "设备操作",
                version = "0.0.1",
                description = "设备操作接口"
        )
)
public class Metadata {
}
