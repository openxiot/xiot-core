#include <tinycore/tiny_log.h>
#include <tinyspec/iot_typedef/product/product.h>
#include <tinyspec/iot_typedef/status/iot_status.h>
#include "${svc.id()}_doInvoke.h"
#include "iid/IID.h"

void ${svc.id()}_doInvoke(ActionOperation *o, Product *product)
{
    switch (o->aid.iid)
    {
<#list svc.actions as a>
        case ${a.iidMacro()}:
            o->status = IOT_STATUS_COMPLETED;
            break;

</#list>
        default:
            o->status = IOT_STATUS_ACTION_NOT_FOUND;
            break;
    }
}
