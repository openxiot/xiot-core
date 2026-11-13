#ifndef __${svc.id()?upper_case}_H__
#define __${svc.id()?upper_case}_H__

#include <tinyspec/iot_typedef/device/service.h>

TINY_BEGIN_DECLS

Service * ${svc.id()}(void);

TINY_END_DECLS

#endif /* __${svc.id()?upper_case}_H__ */
