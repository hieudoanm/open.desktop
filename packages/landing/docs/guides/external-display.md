# External display setup

## Hardware requirements

Your device must support external video output. Common requirements include:

- USB-C DisplayPort Alternate Mode or another manufacturer-supported video path;
- a compatible cable, hub or dock;
- a monitor that accepts the output mode;
- manufacturer/Android software that exposes the display to applications.

A USB-C connector alone does not prove video-output support.

### Nothing and CMF phones

No Nothing or CMF phone - including the Phone (3), Phone (3a), Phone (3a) Pro and CMF Phone models - supports DisplayPort Alt Mode. Their USB-C ports are USB 2.0 and cannot output wired video at all; no cable, dock or app can change this hardware limitation. On these devices the only external-display path is wireless.

## Wireless displays

Where wired output is unavailable, use a wireless display instead:

1. Connect a Chromecast, Miracast adapter or smart TV to the monitor.
2. On the phone, open Settings > Connected devices > Connection preferences > Cast (or the Cast quick-settings tile).
3. Select the wireless display.
4. When Android exposes it as a presentation-capable display, it appears in OpenDesktop's display panel and the desktop shell is presented on it.

Wireless casting has higher latency and lower image quality than a wired connection, and some setups mirror the phone screen instead of providing a separate desktop display.

## Connecting a monitor

1. Unlock the phone.
2. Connect the monitor through the compatible cable or dock.
3. Wait for Android to report the display.
4. Open OpenDesktop's display panel and check whether an external display appears.
5. If the platform permits it, OpenDesktop attempts to present the desktop shell on that display.

## What OpenDesktop can do

- Detect displays reported by Android.
- Show display resolution, density, state and refresh information.
- Present its own desktop shell through Android `Presentation` where supported.
- Scale its own interface.

## What OpenDesktop cannot guarantee as a normal app

- enabling video output on hardware that does not support it;
- changing physical monitor resolution;
- placing arbitrary third-party apps on a selected display;
- moving or resizing arbitrary third-party windows;
- replacing manufacturer or Android desktop-window behaviour.

## Disconnecting

OpenDesktop is designed to dismiss its presentation when Android removes the display. If a display disappears unexpectedly, check the cable/dock and then review the display panel. Physical disconnect/reconnect validation is part of the hardware compatibility roadmap.
