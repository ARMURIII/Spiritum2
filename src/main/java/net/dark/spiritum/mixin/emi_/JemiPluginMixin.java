//package net.dark.spiritum.mixin.emi_;
//
//import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//import com.llamalad7.mixinextras.sugar.Local;
//import dev.emi.emi.jemi.JemiPlugin;
//import mezz.jei.api.recipe.category.IRecipeCategory;
//import mezz.jei.library.plugins.jei.tags.TagInfoRecipeCategory;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//
//import java.util.Set;
//
//@Mixin(value = JemiPlugin.class,remap = false)
//public class JemiPluginMixin {
//    @WrapOperation(method = "register",at = @At(value = "INVOKE", target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z",ordinal = 1))
//    private boolean spiritum$ignoreTagInfoRecipe(Set<?> instance, Object o, Operation<Boolean> original, @Local(name = "c") IRecipeCategory<?> c){
//        if (c instanceof TagInfoRecipeCategory<?,?>) {
//            return true;
//        }
//        return original.call(instance,o);
//    }
//}
