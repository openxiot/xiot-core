#include "${av.id()}.h"
#include "product/iid/IID.h"

Action * ${av.id()}(void)
{
    Action *thiz = NULL;

    do
    {
        thiz = Action_NewInstance(${av.iidMacro()}, "${svc.ns()}", "${av.action.type().name()}", ${av.typeCode()}, NULL);
        if (thiz == NULL)
        {
            break;
        }

<#list av.argumentInIds() as a>
        if (RET_FAILED(Action_InAdd(thiz, ${a?replace("P_", "IID_")})))
        {
            Action_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
<#list av.argumentOutIds() as a>
        if (RET_FAILED(Action_OutAdd(thiz, ${a?replace("P_", "IID_")})))
        {
            Action_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
    } while (false);

    return thiz;
}
