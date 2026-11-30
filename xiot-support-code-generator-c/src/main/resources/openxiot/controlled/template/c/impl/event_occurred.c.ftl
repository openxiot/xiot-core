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
 *     { "piid": ${a.pv().iid()}, "values": [${a.comment()}] },
</#list>
 *   ]
</#if>
 */
TinyRet ${e.notifyId()}(
    Product *product<#list e.args() as a>,
    ${a.decl()}</#list>
)
{
    JsonArray *args = NULL;
    TinyRet ret = TINY_RET_OK;

    RETURN_VAL_IF_FAIL(product, TINY_RET_E_NULL_PTR);

    do
    {
        args = JsonArray_New();
        if (args == NULL)
        {
            ret = TINY_RET_E_NO_MEMORY;
            break;
        }

<#list e.args() as a>
        {   /* 参数 ${a?index + 1}/${e.args()?size}：piid=${a.pv().iid()} ${a.comment()}（${a.pv().name()}） */
            JsonObject *arg = JsonObject_New();
            JsonArray *values = JsonArray_New();

            if (arg == NULL || values == NULL)
            {
                ret = TINY_RET_E_NO_MEMORY;
            }

            if (!RET_FAILED(ret))
            {
<#if a.pv().combination()>
<#if a.list()>
                if (${a.name()} != NULL)
                {
                    uint32_t i = 0;

                    for (i = 0; i < ${a.name()}->count; ++i)
                    {
                        JsonObject *value = ${a.pv().structName()}_ToJsonObject(${a.name()}->items[i]);

                        if (value == NULL)
                        {
                            ret = TINY_RET_E_PARAM_INVALID;
                            break;
                        }

                        /* AddObject 接管 value 的所有权（失败时 JsonValue_NewObject 也已释放） */
                        ret = JsonArray_AddObject(values, value);
                        if (RET_FAILED(ret))
                        {
                            break;
                        }
                    }
                }
<#else>
                {
                    JsonObject *value = ${a.pv().structName()}_ToJsonObject(${a.valueExpr()});

                    if (value == NULL)
                    {
                        ret = TINY_RET_E_PARAM_INVALID;
                    }
                    else
                    {
                        /* AddObject 接管 value 的所有权（失败时 JsonValue_NewObject 也已释放） */
                        ret = JsonArray_AddObject(values, value);
                    }
                }
</#if>
<#else>
<#if a.list()>
                if (${a.name()} != NULL)
                {
                    uint32_t i = 0;

                    for (i = 0; i < ${a.name()}_count; ++i)
                    {
                        ret = ${a.pv().jsonArrayAddExpr("values", a.name() + "[i]")};
                        if (RET_FAILED(ret))
                        {
                            break;
                        }
                    }
                }
<#else>
                ret = ${a.pv().jsonArrayAddExpr("values", a.valueExpr())};
</#if>
</#if>
            }

            if (!RET_FAILED(ret))
            {
                ret = JsonObject_PutInteger(arg, "piid", ${a.iidMacro()});
            }

            if (!RET_FAILED(ret))
            {
                /* PutArray 接管 values 的所有权（失败时 JsonValue_NewArray 也已释放） */
                ret = JsonObject_PutArray(arg, "values", values);
                values = NULL;
            }

            if (!RET_FAILED(ret))
            {
                /* AddObject 接管 arg 的所有权（失败时 JsonValue_NewObject 也已释放） */
                ret = JsonArray_AddObject(args, arg);
                arg = NULL;
            }

            JsonArray_Delete(values);
            JsonObject_Delete(arg);

            if (RET_FAILED(ret))
            {
                break;
            }
        }

</#list>
        Product_NotifyEventOccurred(product, ${s.iidMacro()}, ${e.iidMacro()}, args);
    } while (false);

    JsonArray_Delete(args);

    return ret;
}

</#list>
</#list>
