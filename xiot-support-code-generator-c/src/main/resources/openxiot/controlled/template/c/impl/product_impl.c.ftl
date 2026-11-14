#include "product_impl.h"

<#list services as s>
<#list s.properties as p>
<#if !p.combination() && (p.property.readable() || p.combinationMember)>
// 读：${s.comment()}.${p.comment()}
${p.implType()} ${p.implGetterId()}(void)
{
    /* TODO: 由工程师实现具体读取 */
<#if p.implType() == "const char *">
    return "";
<#elseif p.implType() == "bool">
    return false;
<#else>
    return 0;
</#if>
}

</#if>
<#if !p.combination() && (p.property.writable() || p.combinationMember)>
// 写：${s.comment()}.${p.comment()}
void ${p.implSetterId()}(${p.implType()} value)
{
    /* TODO: 由工程师实现具体写入 */
    (void) value;
}

</#if>
</#list>
<#list s.actions as a>
// 动作：${s.comment()}.${a.comment()}
void ${a.implInvokeId()}(${a.invokeArgsDecl()})
{
    /* TODO: 由工程师实现动作，自行转换入参/出参 */
<#list a.outArgProps() as pv>
    <#if pv.implType() == "const char *">
    *out_${pv?index} = "";
    <#else>
    *out_${pv?index} = 0;
    </#if>
</#list>
}

</#list>
</#list>
