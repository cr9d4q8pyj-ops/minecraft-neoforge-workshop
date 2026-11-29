# Better Pets 社区指令 API v1

目标环境：Minecraft 1.21.1、NeoForge 21.1.267 或同一 21.1 系列的后续兼容版本、Better Pets 0.2.0、Java 21。

## 依赖

将 Better Pets 的正式 JAR 放入扩展项目的 `libs` 目录，使用：

```groovy
// 仅用于编译 API。开发运行时另外安装正式 JAR。
compileOnly files('libs/betterpets-1.21.1-0.2.0.jar')
```

在扩展模组的 `neoforge.mods.toml` 中声明（将 `myaddon` 换成你的 mod ID）：

```toml
[[dependencies.myaddon]]
modId="betterpets"
type="required"
versionRange="[0.2.0,0.3)"
ordering="AFTER"
side="BOTH"
```

不要把 Better Pets 的类打包进扩展 JAR。注册和执行代码放在 common/server 可加载的包中，避免引用 `net.minecraft.client`。

## 注册示例

在扩展模组构造函数中，将以下方法注册到自己的 mod event bus：

```java
modEventBus.addListener(MyPetCommands::onCommonSetup);
```

示例注册一个仅对狗显示的社区指令：

```java
package example.myaddon;

import com.vicoleagues.betterpets.api.PetCommand;
import com.vicoleagues.betterpets.api.PetCommandContext;
import com.vicoleagues.betterpets.api.PetCommands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public final class MyPetCommands {
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> PetCommands.register(
                ResourceLocation.fromNamespaceAndPath("myaddon", "greet_dog"),
                new PetCommand() {
                    @Override
                    public String translationKey() {
                        return "command.myaddon.greet_dog";
                    }

                    @Override
                    public int order() { return 100; }

                    @Override
                    public boolean isAvailable(PetCommandContext context) {
                        return context.pet() instanceof Wolf;
                    }

                    @Override
                    public void execute(PetCommandContext context) {
                        context.owner().displayClientMessage(
                                Component.translatable("message.myaddon.dog_greeting",
                                        context.pet().getDisplayName()), true);
                    }
                }
        ));
    }
}
```

在扩展模组客户端资源 `assets/myaddon/lang/zh_cn.json` 中提供：

```json
{
  "command.myaddon.greet_dog": "向狗打招呼",
  "message.myaddon.dog_greeting": "%s 听到了你的招呼。"
}
```

翻译资源应安装到客户端。仅添加服务端动作的指令不需要额外客户端处理器；涉及新界面、粒子或自定义网络数据时，扩展模组负责自己的客户端部分。

## 接口约定

- `PetCommands.API_VERSION`：当前为 `1`。
- `register(ResourceLocation, PetCommand)`：在 common setup 的 `enqueueWork` 中调用一次；ID 使用自己的命名空间。重复 ID 或超过 128 项会抛出异常。
- `translationKey()`：稳定的非空语言键，最长 256 个字符。
- `order()`：越小越靠前，默认 100；相同数值按注册 ID 排序。内置指令使用 0～40。
- `isAvailable(context)`：在生成菜单及执行前都可能调用；只查询状态，不消耗物品、不修改宠物。
- `execute(context)`：在服务端主线程执行。进入前已核对玩家身份、狗猫类型、驯服、归属、存活、世界和 8 格距离；扩展指令仍需核对自身的物品、冷却等条件。
- `context.owner()`：发出指令的 `ServerPlayer`。
- `context.pet()`：已核验的 `TamableAnimal`，实际类型为 `Wolf` 或 `Cat`。

服务端下发菜单条目，客户端仅发送宠物 ID、UUID 与指令 ID，不接受客户端提供的执行逻辑。指令执行后刷新菜单；一项扩展指令抛出运行时异常时，服务端会记录该指令 ID 及堆栈。

API 代码也包含在 `-sources.jar` 中。后续新增内置指令将继续使用这套接口。
