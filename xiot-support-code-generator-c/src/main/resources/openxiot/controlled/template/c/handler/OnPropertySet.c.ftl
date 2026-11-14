#include <tinycore/tiny_log.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "OnPropertySet.h"
#include "product/iid/IID.h"
<#list services as s>
#include "${s.id()}/${s.id()}_doSet.h"
</#list>

void OnPropertySet(PropertyOperation *o, void *product)
{
    switch (o->pid.siid)
    {
<#list services as s>
        case ${s.iidMacro()}:
            ${s.id()}_doSet(o, (Product *) product);
            break;

</#list>
        default:
            o->status = IOT_STATUS_SERVICE_NOT_FOUND;
            break;
    }
}
