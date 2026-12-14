# Standalone consumer

This Android application demonstrates the public uihelper API independently of
any host application. It includes adaptive navigation, cards, dialogs, checklist
rows, icon tiles, inline settings choices and bounded list items.

The application supports source and binary dependencies. Source consumption
uses Gradle composite substitution; binary consumption resolves the library
and asset plugin through Maven coordinates without requiring their source
checkouts.

| Gradle property | Purpose |
| --- | --- |
| `uihelper.smoke.binary` | Select binary dependency resolution instead of composite substitution. |
| `uihelper.version` | Library publication version for binary consumption. |
| `uihelper.glasmio.pluginVersion` | Asset plugin publication version. |

The application uses its own resource directory and symbol retention declaration.
Release assets are reduced by the plugin; Debug assets remain intact.
