package cn.geekcity.xiot.resty.web.interceptor;

import cn.geekcity.xiot.resty.web.filter.RestCorsFilter;

import javax.ws.rs.container.DynamicFeature;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.FeatureContext;

public class RestDynamicFeature implements DynamicFeature {

    // 可拦截resource类中带有MyAnnotation注解的方法，然后将相关拦截器注册到featureContext中，
    // 当调用加注解的方法时，从而进入拦截器里进行处理
    @Override
    public void configure(ResourceInfo resourceInfo, FeatureContext context) {
        context.register(new RestCorsFilter());

//        if (null != resourceInfo.getResourceMethod() &&
//                null != resourceInfo.getResourceMethod().getDeclaredAnnotation(MyAnnotation.class)) {
//            featureContext.register(new MyFilter(resourceInfo));
//        }
    }
}
