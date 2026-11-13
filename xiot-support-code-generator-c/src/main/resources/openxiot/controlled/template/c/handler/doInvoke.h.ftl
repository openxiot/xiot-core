#ifndef __${svc.id()}_doInvoke_H__
#define __${svc.id()}_doInvoke_H__

#include <tinyspec/iot_typedef/operation/action_operation.h>
#include <tinyspec/iot_typedef/product/product.h>

TINY_BEGIN_DECLS

void ${svc.id()}_doInvoke(ActionOperation *o, Product *product);

TINY_END_DECLS

#endif /* __${svc.id()}_doInvoke_H__ */
