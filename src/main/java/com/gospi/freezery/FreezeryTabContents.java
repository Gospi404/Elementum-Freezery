package com.gospi.freezery;

import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import com.gospi.freezery.init.FreezeryModTabs;
import com.gospi.freezery.init.FreezeryModItems;

/**
 * Добавляет предметы во вкладку мода. FreezeryModTabs генерируется MCreator при каждой сборке,
 * поэтому правки в нём пропадают, а этот файл MCreator не трогает.
 */
@EventBusSubscriber(modid = FreezeryContent.MODID)
public class FreezeryTabContents {

	@SubscribeEvent
	public static void buildTabContents(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey().equals(FreezeryModTabs.ELEMETUM_FREEZERY.getKey())) {
			event.accept(FreezeryModItems.ICE_BALL.get());
			event.accept(FreezeryContent.BLUEBERRY.get());
			event.accept(FreezeryContent.BLUEBERRY_PIE.get());
			event.accept(FreezeryContent.BLUEBERRY_COOKIE.get());
		}
	}
}