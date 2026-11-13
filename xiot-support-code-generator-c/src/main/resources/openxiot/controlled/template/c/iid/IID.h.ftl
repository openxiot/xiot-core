/**
 * @file    IID.h
 * @brief   Instance IDs for ${productId}
 */
#ifndef __IID_H__
#define __IID_H__

<#list services as s>
#define ${s.iidMacro()}                                                        ${s.iid()}
<#list s.properties as p>
#define ${p.iidMacro()}                                                        ${p.iid()}
</#list>
<#list s.actions as a>
#define ${a.iidMacro()}                                                        ${a.iid()}
</#list>
<#list s.events as e>
#define ${e.iidMacro()}                                                        ${e.iid()}
</#list>

</#list>
#endif /* __IID_H__ */
