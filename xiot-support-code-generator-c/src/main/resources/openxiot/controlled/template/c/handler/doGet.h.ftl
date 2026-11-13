#ifndef __${svc.id()}_doGet_H__
#define __${svc.id()}_doGet_H__

#include <tinyspec/iot_typedef/operation/property_operation.h>
#include <tinyspec/iot_typedef/product/product.h>

TINY_BEGIN_DECLS

void ${svc.id()}_doGet(PropertyOperation *o, Product *product);

TINY_END_DECLS

#endif /* __${svc.id()}_doGet_H__ */
