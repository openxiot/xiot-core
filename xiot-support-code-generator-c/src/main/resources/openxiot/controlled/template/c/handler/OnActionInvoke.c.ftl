#include <tinycore/tiny_log.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "product/iid/IID.h"
<#list services as s>
<#if s.actions?has_content>
#include "${s.id()}/${s.id()}_doInvoke.h"
</#if>
</#list>

void OnActionInvoke(ActionOperation *o, void *product)
{
    switch (o->aid.siid)
    {
<#list services as s>
<#if s.actions?has_content>
        case ${s.iidMacro()}:
            ${s.id()}_doInvoke(o, (Product *) product);
            break;

</#if>
</#list>
        default:
            o->status = IOT_STATUS_SERVICE_NOT_FOUND;
            break;
    }
}
