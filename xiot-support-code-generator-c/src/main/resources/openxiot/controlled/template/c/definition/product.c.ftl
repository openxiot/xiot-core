#include <tinycore/tiny_list.h>
<#list services as s>
#include "${definitionFolder}/${s.id()}/${s.id()}.h"
</#list>
#include "${handlerFolder}/OnPropertyGet.h"
#include "${handlerFolder}/OnPropertySet.h"
#include "${handlerFolder}/OnActionInvoke.h"
#include "${definitionFolder}/${productId}.h"

Product * ${productId}(const char *serialNumber)
{
    Product *thiz = NULL;

    do
    {
        thiz = Product_New();
        if (thiz == NULL)
        {
            break;
        }

        thiz->onGet = OnPropertyGet;
        thiz->onSet = OnPropertySet;
        thiz->onInvoke = OnActionInvoke;

<#list services as s>
        if (RET_FAILED(TinyList_AddTail(&thiz->device.services, ${s.id()}())))
        {
            Product_Delete(thiz);
            thiz = NULL;
            break;
        }

</#list>
        (void) serialNumber;
    } while (false);

    return thiz;
}
