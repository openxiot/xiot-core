#include "${svc.id()}_doGet.h"
#include "product/iid/IID.h"
#include <tinyspec/typedef/product/product.h>
#include <tinyspec/typedef/status/iot_status.h>

<#list svc.properties as p>
<#if p.property.readable()>
#include "properties/${p.id()}_doGet.h"
</#if>
</#list>
<#assign hasGet = false>
<#list svc.properties as p>
<#if p.property.readable()><#assign hasGet = true></#if>
</#list>

void ${svc.id()}_doGet(PropertyOperation *o, Product *product)
{
<#if !hasGet>
    (void) product;

</#if>
    switch (o->pid.iid)
    {
<#list svc.properties as p>
<#if p.property.readable()>
        case ${p.iidMacro()}:
            ${p.id()}_doGet(o, product);
            break;

</#if>
</#list>
        default:
            o->status = IOT_STATUS_PROPERTY_NOT_FOUND;
            break;
    }
}
