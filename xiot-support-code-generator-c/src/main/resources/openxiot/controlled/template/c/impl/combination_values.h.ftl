#ifndef __COMBINATION_VALUES_H__
#define __COMBINATION_VALUES_H__

#include <tinycore/tiny_typedef.h>
#include <tinycore/json_object.h>

TINY_BEGIN_DECLS

<#list combinations.structs as c>
/** 组合属性：${c.service.comment()}.${c.comment()}（成员：<#list c.memberViews() as m>${m.memberName()}<#if m?has_next>、</#if></#list>） */
typedef struct
{
<#list c.memberViews() as m>
    ${m.structFieldType()} ${m.memberName()};<#if m.comment()?has_content>   /* ${m.comment()} */</#if>
</#list>
} ${c.structName()};

/**
 * ${c.structName()} -> JSON 对象（键为成员 piid，wire 规范形态）。
 * 字符串成员不转移所有权；失败返回 NULL。
 */
JsonObject * ${c.structName()}_ToJsonObject(${c.structName()} value);

/**
 * JSON 对象 -> ${c.structName()}。
 * 成员缺失或类型不符返回错误；字符串成员指向 JSON 对象内部，生命周期由调用方保证。
 */
TinyRet ${c.structName()}_FromJsonObject(const JsonObject *object, ${c.structName()} *value);

</#list>
<#list combinations.listStructs as c>
/** 组合列表：${c.comment()}（作为可重复的动作/事件参数） */
typedef struct
{
    ${c.structName()} *items;
    uint32_t count;
} ${c.listStructName()};

${c.listStructName()} * ${c.listStructName()}_New(uint32_t count);
void ${c.listStructName()}_Delete(${c.listStructName()} *thiz);

</#list>
TINY_END_DECLS

#endif /* __COMBINATION_VALUES_H__ */
