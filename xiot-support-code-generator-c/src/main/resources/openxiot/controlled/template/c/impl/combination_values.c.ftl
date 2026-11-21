/*
 * combination_values.c — 组合属性的 struct <-> JSON 转换
 *
 * 由 tiny-spec 的 PropertyOperation / ArgumentOperation 持有规范化后的组合值：
 * 键为成员 piid 的裸字符串（如 {"8": 1, "9": 512}）。
 */
#include "combination_values.h"

#include <tinycore/json_boolean.h>
#include <tinycore/json_number.h>
#include <tinycore/json_string.h>
#include <tinycore/json_value.h>
#include <tinycore/tiny_alloc.h>

<#list combinations.structs as c>
JsonObject * ${c.structName()}_ToJsonObject(${c.structName()} value)
{
    JsonObject *object = NULL;
    TinyRet ret = TINY_RET_OK;

    do
    {
        object = JsonObject_New();
        if (object == NULL)
        {
            break;
        }

<#list c.memberViews() as m>
<#if m.combination()>
        {
            JsonObject *member_${m.iid()} = ${m.structName()}_ToJsonObject(value.${m.memberName()});

            if (member_${m.iid()} == NULL)
            {
                ret = TINY_RET_E_PARAM_INVALID;
                break;
            }

            ret = JsonObject_PutObject(object, "${m.iid()}", member_${m.iid()});
            if (RET_FAILED(ret))
            {
                JsonObject_Delete(member_${m.iid()});
                break;
            }
        }

<#elseif m.isResultString()>
        if (value.${m.memberName()} == NULL)
        {
            ret = JsonObject_PutNull(object, "${m.iid()}");
        }
        else
        {
            ret = ${m.jsonPutExpr("object", "value." + m.memberName())};
        }

        if (RET_FAILED(ret))
        {
            break;
        }

<#else>
        ret = ${m.jsonPutExpr("object", "value." + m.memberName())};
        if (RET_FAILED(ret))
        {
            break;
        }

</#if>
</#list>
    } while (false);

    if (RET_FAILED(ret) || object == NULL)
    {
        JsonObject_Delete(object);
        object = NULL;
    }

    return object;
}

TinyRet ${c.structName()}_FromJsonObject(const JsonObject *object, ${c.structName()} *value)
{
    TinyRet ret = TINY_RET_OK;

    RETURN_VAL_IF_FAIL(object, TINY_RET_E_NULL_PTR);
    RETURN_VAL_IF_FAIL(value, TINY_RET_E_NULL_PTR);

    memset(value, 0, sizeof(${c.structName()}));

    do
    {
<#list c.memberViews() as m>
<#if m.combination()>
        {
            JsonObject *member_${m.iid()} = JsonObject_GetObject(object, "${m.iid()}");

            if (member_${m.iid()} == NULL)
            {
                ret = TINY_RET_E_PARAM_INVALID;
                break;
            }

            ret = ${m.structName()}_FromJsonObject(member_${m.iid()}, &value->${m.memberName()});
            if (RET_FAILED(ret))
            {
                break;
            }
        }

<#elseif m.isResultString()>
        value->${m.memberName()} = JsonObject_GetStringValue(object, "${m.iid()}");
        if (value->${m.memberName()} == NULL)
        {
            ret = TINY_RET_E_PARAM_INVALID;
            break;
        }

<#elseif m.boolKind()>
        {
            JsonBoolean *member_${m.iid()} = JsonObject_GetBoolean(object, "${m.iid()}");

            if (member_${m.iid()} == NULL)
            {
                ret = TINY_RET_E_PARAM_INVALID;
                break;
            }

            value->${m.memberName()} = JsonBoolean_GetValue(member_${m.iid()});
        }

<#else>
        {
            JsonNumber *member_${m.iid()} = JsonObject_GetNumber(object, "${m.iid()}");

            if (member_${m.iid()} == NULL)
            {
                ret = TINY_RET_E_PARAM_INVALID;
                break;
            }
<#if m.floatKind()>

            value->${m.memberName()} = (float) JsonNumber_GetFloat(member_${m.iid()});
<#else>

            value->${m.memberName()} = (${m.implType()}) JsonNumber_GetInteger(member_${m.iid()});
</#if>
        }

</#if>
</#list>
    } while (false);

    return ret;
}

</#list>
<#list combinations.listStructs as c>
${c.listStructName()} * ${c.listStructName()}_New(uint32_t count)
{
    ${c.listStructName()} *thiz = NULL;

    do
    {
        thiz = (${c.listStructName()} *) tiny_calloc(1, sizeof(${c.listStructName()}));
        if (thiz == NULL)
        {
            break;
        }

        if (count == 0)
        {
            break;
        }

        thiz->items = (${c.structName()} *) tiny_calloc(count, sizeof(${c.structName()}));
        if (thiz->items == NULL)
        {
            tiny_free(thiz);
            thiz = NULL;
            break;
        }

        thiz->count = count;
    } while (false);

    return thiz;
}

void ${c.listStructName()}_Delete(${c.listStructName()} *thiz)
{
    if (thiz == NULL)
    {
        return;
    }

    tiny_free(thiz->items);
    tiny_free(thiz);
}

</#list>
