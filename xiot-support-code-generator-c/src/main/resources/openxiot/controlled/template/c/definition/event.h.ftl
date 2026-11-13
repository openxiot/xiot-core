#ifndef __${ev.id()?upper_case}_H__
#define __${ev.id()?upper_case}_H__

#include <tinyspec/iot_typedef/device/event.h>

TINY_BEGIN_DECLS

Event * ${ev.id()}(void);

TINY_END_DECLS

#endif /* __${ev.id()?upper_case}_H__ */
