/*
 * event_occurred.c — 事件通知封装
 *
 * 由应用层调用，构造事件参数并交给 Product_NotifyEventOccurred 发送
 * 一条 message/event-occurred 通知。
 */
#include "event_occurred.h"

#include <tinycore/json_array.h>
#include <tinycore/json_object.h>
#include <tinycore/json_value.h>

#include "product/iid/IID.h"

<#list services as s>
<#list s.events as e>
/*
 * 向目标 Product 发送 ${s.comment()}.${e.comment()} 事件（${s.iidMacro()} / eiid=${e.iid()}）。
 * 参数按事件定义组装为 wire 格式：
<#if e.args()?size == 0>
 *   arguments: []
<#else>
 *   arguments: [
<#list e.args() as a>
 *     { "piid": ${a.iid()}, "values": [${a.comment()}] },
</#list>
 *   ]
</#if>
 */
void ${e.notifyId()}(
    Product *product<#list e.args() as a>,
    ${a.implType()} ${e.argName(a?index)}</#list>
)
{
    JsonArray *args = NULL;

    if (product == NULL)
    {
        return;
    }

    do
    {
        args = JsonArray_New();
        if (args == NULL)
        {
            break;
        }

<#if e.args()?size == 0>
        Product_NotifyEventOccurred(product, ${s.iidMacro()}, ${e.iidMacro()}, args);
<#else>
<#list e.args() as a>
        {   /* 参数 ${a?index + 1}/${e.args()?size}：piid=${a.iid()} ${a.comment()}（${a.name()}） */
            JsonObject *arg = JsonObject_New();
            JsonArray *values = JsonArray_New();
            if (arg == NULL || values == NULL)
            {
                JsonArray_Delete(values);
                JsonObject_Delete(arg);
                break;
            }

            TinyRet ret = ${e.addValueExpr(a?index)};
            if (RET_FAILED(ret) || RET_FAILED(JsonObject_PutInteger(arg, "piid", ${a.iidMacro()})))
            {
                JsonArray_Delete(values);
                JsonObject_Delete(arg);
                break;
            }

            /* PutArray 接管 values 的所有权：此后不再由本块释放 */
            ret = JsonObject_PutArray(arg, "values", values);
            if (RET_FAILED(ret))
            {
                JsonArray_Delete(values); /* PutArray 失败：未接管 */
                JsonObject_Delete(arg);
                break;
            }

            /* AddObject 接管 arg 的所有权 */
            if (RET_FAILED(JsonArray_AddObject(args, arg)))
            {
                JsonObject_Delete(arg); /* AddObject 失败：arg 未归 args */
                break;
            }
        }

</#list>
        Product_NotifyEventOccurred(product, ${s.iidMacro()}, ${e.iidMacro()}, args);
</#if>
    } while (false);

    JsonArray_Delete(args);
}

</#list>
</#list>