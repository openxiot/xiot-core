#ifndef __${av.id()?upper_case}_H__
#define __${av.id()?upper_case}_H__

#include <tinyspec/iot_typedef/device/action.h>

TINY_BEGIN_DECLS

Action * ${av.id()}(void);

TINY_END_DECLS

#endif /* __${av.id()?upper_case}_H__ */
