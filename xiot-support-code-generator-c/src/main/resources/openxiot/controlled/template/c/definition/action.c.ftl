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

<#list av.inArgs() as arg>
        if (RET_FAILED(Action_InAddEx(thiz, ${arg.iidMacro()}, ${arg.minRepeat()}, ${arg.maxRepeat()})))
        {
            Action_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
<#list av.outArgs() as arg>
        if (RET_FAILED(Action_OutAddEx(thiz, ${arg.iidMacro()}, ${arg.minRepeat()}, ${arg.maxRepeat()})))
        {
            Action_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
    } while (false);

    return thiz;
}
