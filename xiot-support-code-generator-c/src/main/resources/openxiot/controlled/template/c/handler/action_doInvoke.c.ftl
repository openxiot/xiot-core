#include "${av.id()}_doInvoke.h"
#include <tinycore/json_array.h>
#include <tinycore/json_number.h>
#include <tinycore/json_object.h>
#include <tinycore/json_string.h>
#include <tinycore/json_value.h>
#include <tinycore/tiny_alloc.h>
#include <tinyspec/typedef/product/product.h>
#include <tinyspec/typedef/status/iot_status.h>
#include "product/iid/IID.h"
#include "impl/product_impl.h"
<#macro freePrevListInputs currentIndex indent>
<#list av.inArgs() as prev>
<#assign ppv = prev.pv()>
<#if prev?index lt currentIndex && prev.list()>
<#if ppv.combination()>
${indent}${ppv.listStructName()}_Delete(in_${prev?index});
<#else>
${indent}tiny_free(in_${prev?index});
</#if>
</#if>
</#list>
</#macro>

void ${av.id()}_doInvoke(ActionOperation *o, Product *product)
{
    (void) product;

<#if av.hasOut()>
    TinyRet ret = TINY_RET_OK;
</#if>
<#list av.inArgs() as arg>
<#assign pv = arg.pv()>
    ArgumentOperation *arg_${arg?index} = ActionOperation_GetIn(o, ${arg.iidMacro()});
<#if pv.combination()>
<#if arg.list()>
    ${pv.listStructName()} *in_${arg?index} = NULL;
<#else>
    ${pv.structName()} in_${arg?index};
</#if>
<#else>
<#if arg.list()>
    ${pv.listLocalType()} in_${arg?index} = NULL;
    uint32_t in_${arg?index}_count = 0;
<#else>
    ${pv.implType()} in_${arg?index} = ${pv.zeroValue()};
</#if>
</#if>
</#list>
<#if av.hasOut()>
    const ${av.implResultId()} *result = NULL;
</#if>
<#list av.inArgs() as arg>
<#if arg.pv().combination() && !arg.list()>

    memset(&in_${arg?index}, 0, sizeof(in_${arg?index}));
</#if>
</#list>

<#list av.inArgs() as arg>
<#assign pv = arg.pv()>
<#-- 入参 ${arg?index + 1}/${av.inArgs()?size}：${arg.iidMacro()} ${arg.comment()}（${pv.name()}）-->
<#if pv.combination()>
<#if arg.list()>
    if (arg_${arg?index} != NULL)
    {
        uint32_t i = 0;

        in_${arg?index} = ${pv.listStructName()}_New(JsonArray_GetSize(&arg_${arg?index}->values));
        if (in_${arg?index} == NULL)
        {
<@freePrevListInputs currentIndex=arg?index indent="            "/>
            o->status = IOT_STATUS_INTERNAL_ERROR;
            return;
        }

        for (i = 0; i < in_${arg?index}->count; ++i)
        {
            JsonObject *item = JsonArray_GetObject(&arg_${arg?index}->values, i);

            if (item == NULL || RET_FAILED(${pv.structName()}_FromJsonObject(item, &in_${arg?index}->items[i])))
            {
                ${pv.listStructName()}_Delete(in_${arg?index});
<@freePrevListInputs currentIndex=arg?index indent="                "/>
                o->status = IOT_STATUS_ACTION_IN_VALUE_INVALID;
                return;
            }
        }
    }

<#else>
    if (arg_${arg?index} != NULL && JsonArray_GetSize(&arg_${arg?index}->values) > 0)
    {
        JsonObject *item = JsonArray_GetObject(&arg_${arg?index}->values, 0);

        if (item == NULL || RET_FAILED(${pv.structName()}_FromJsonObject(item, &in_${arg?index})))
        {
<@freePrevListInputs currentIndex=arg?index indent="            "/>
            o->status = IOT_STATUS_ACTION_IN_VALUE_INVALID;
            return;
        }
    }

</#if>
<#else>
<#if arg.list()>
    if (arg_${arg?index} != NULL)
    {
        uint32_t i = 0;

        in_${arg?index}_count = JsonArray_GetSize(&arg_${arg?index}->values);
        if (in_${arg?index}_count > 0)
        {
            in_${arg?index} = (${pv.listLocalType()}) tiny_calloc(in_${arg?index}_count, ${pv.listItemSizeExpr()});
            if (in_${arg?index} == NULL)
            {
<@freePrevListInputs currentIndex=arg?index indent="                "/>
                o->status = IOT_STATUS_INTERNAL_ERROR;
                return;
            }
        }

        for (i = 0; i < in_${arg?index}_count; ++i)
        {
            JsonValue *item = JsonArray_GetValue(&arg_${arg?index}->values, i);

            if (item == NULL)
            {
                tiny_free(in_${arg?index});
<@freePrevListInputs currentIndex=arg?index indent="                "/>
                o->status = IOT_STATUS_ACTION_IN_VALUE_INVALID;
                return;
            }

            in_${arg?index}[i] = ${pv.extractValueExpr("item")};
        }
    }

<#else>
    if (arg_${arg?index} != NULL && JsonArray_GetSize(&arg_${arg?index}->values) > 0)
    {
        JsonValue *item = JsonArray_GetValue(&arg_${arg?index}->values, 0);

        if (item == NULL)
        {
<@freePrevListInputs currentIndex=arg?index indent="            "/>
            o->status = IOT_STATUS_ACTION_IN_VALUE_INVALID;
            return;
        }

        in_${arg?index} = ${pv.extractValueExpr("item")};
    }

</#if>
</#if>
</#list>
<#if av.hasOut()>
    result = ${av.implInvokeId()}(${av.invokeCallArgs()});
    if (result == NULL)
    {
        o->status = IOT_STATUS_INTERNAL_ERROR;
    }
    else
    {
<#list av.outArgs() as arg>
<#assign pv = arg.pv()>
        {
<#if pv.combination()>
<#if arg.list()>
            ArgumentOperation *out_${arg?index} = ActionOperation_EnsureOut(o, ${arg.iidMacro()});
            uint32_t i = 0;

            if (out_${arg?index} == NULL)
            {
                ret = TINY_RET_E_NO_MEMORY;
            }
            else
            {
                for (i = 0; i < result->${arg.name()}.count; ++i)
                {
                    JsonObject *value = ${pv.structName()}_ToJsonObject(result->${arg.name()}.items[i]);

                    if (value == NULL)
                    {
                        ret = TINY_RET_E_PARAM_INVALID;
                        break;
                    }

                    /* AddObject 接管 value 的所有权（失败时 JsonValue_NewObject 也已释放） */
                    ret = JsonArray_AddObject(&out_${arg?index}->values, value);
                    if (RET_FAILED(ret))
                    {
                        break;
                    }
                }
            }
<#else>
            ArgumentOperation *out_${arg?index} = ActionOperation_EnsureOut(o, ${arg.iidMacro()});

            if (out_${arg?index} == NULL)
            {
                ret = TINY_RET_E_NO_MEMORY;
            }
            else
            {
                JsonObject *value = ${pv.structName()}_ToJsonObject(result->${arg.name()});

                if (value == NULL)
                {
                    ret = TINY_RET_E_PARAM_INVALID;
                }
                else
                {
                    /* AddObject 接管 value 的所有权（失败时 JsonValue_NewObject 也已释放） */
                    ret = JsonArray_AddObject(&out_${arg?index}->values, value);
                }
            }
</#if>
<#else>
<#if arg.list()>
            ArgumentOperation *out_${arg?index} = ActionOperation_EnsureOut(o, ${arg.iidMacro()});
            uint32_t i = 0;

            if (out_${arg?index} == NULL)
            {
                ret = TINY_RET_E_NO_MEMORY;
            }
            else
            {
                for (i = 0; i < result->${arg.name()}_count; ++i)
                {
                    ret = ${pv.jsonArrayAddExpr("&out_" + arg?index + "->values", "result->" + arg.name() + "[i]")};
                    if (RET_FAILED(ret))
                    {
                        break;
                    }
                }
            }
<#else>
            ArgumentOperation *out_${arg?index} = ActionOperation_EnsureOut(o, ${arg.iidMacro()});

            if (out_${arg?index} == NULL)
            {
                ret = TINY_RET_E_NO_MEMORY;
            }
            else
            {
                ret = ${pv.jsonArrayAddExpr("&out_" + arg?index + "->values", "result->" + arg.name())};
            }
</#if>
</#if>
        }

</#list>
        ${av.implResultId()}_Delete((${av.implResultId()} *)result);

        if (RET_FAILED(ret))
        {
            o->status = IOT_STATUS_INTERNAL_ERROR;
        }
        else
        {
            o->status = IOT_STATUS_COMPLETED;
        }
    }
<#else>
    ${av.implInvokeId()}(${av.invokeCallArgs()});
    o->status = IOT_STATUS_COMPLETED;
</#if>

<#list av.inArgs() as arg>
<#if arg.pv().combination() && arg.list()>
    ${arg.pv().listStructName()}_Delete(in_${arg?index});
<#elseif !arg.pv().combination() && arg.list()>
    tiny_free(in_${arg?index});
</#if>
</#list>
}
