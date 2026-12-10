package com.bobmowzie.mowziesmobs.client.render.entity.player;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelGeckoPlayerFirstPerson;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelGeckoPlayerThirdPerson;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieAnimationController;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.capability.AbilityData;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import org.jetbrains.annotations.Nullable;

public abstract class GeckoPlayer implements GeoEntity {

	protected Object renderer;
	protected MowzieGeoModel<GeckoPlayer> model;
	protected MowzieAnimationController<GeckoPlayer> controller;

	private int tickTimer = 0;

	private Player player;
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	public static final String THIRD_PERSON_CONTROLLER_NAME = "thirdPersonAnimation";
	public static final String FIRST_PERSON_CONTROLLER_NAME = "firstPersonAnimation";

	public enum Perspective {
		FIRST_PERSON,
		THIRD_PERSON
	}

	public GeckoPlayer(Player player) {
		this.player = player;
		setup(player);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controller = new MowzieAnimationController<>(getControllerName(), 0, this::predicate, 0);
		controllers.add(controller);
	}

	public MowzieAnimationController<GeckoPlayer> getController() {
		return controller;
	}

	public Player getPlayer() {
		return player;
	}

	public void tick() {
		tickTimer++;
	}

	private static RawAnimation IDLE_ANIMATION = RawAnimation.begin().thenLoop("idle");
	public <E extends GeoEntity> PlayState predicate(AnimationTest<E> e) {
		e.controller().setTransitionTicks(0);
		Player player = getPlayer();
		if (player == null) {
			return PlayState.STOP;
		}
		AbilityData abilityData = DataHandler.getData(player, DataHandler.ABILITY_DATA);
		if (abilityData == null) {
			return PlayState.STOP;
		}

		if (abilityData.getActiveAbility() != null) {
			return abilityData.animationPredicate(e, getPerspective());
		}
		else {
			e.controller().setAnimation(IDLE_ANIMATION);
			return PlayState.CONTINUE;
		}
	}

	@Nullable
	public static GeckoPlayer getGeckoPlayer(Player player, Perspective perspective) {
		if (perspective == Perspective.FIRST_PERSON) return GeckoFirstPersonRenderer.GECKO_PLAYER_FIRST_PERSON;
        return DataHandler.getData(player, DataHandler.PLAYER_DATA).getGeckoPlayer();
    }

	public static MowzieAnimationController<GeckoPlayer> getAnimationController(Player player, Perspective perspective) {
        GeckoPlayer geckoPlayer;
        
		if (perspective == Perspective.FIRST_PERSON) {
			geckoPlayer = GeckoFirstPersonRenderer.GECKO_PLAYER_FIRST_PERSON;
		} else {
			geckoPlayer = DataHandler.getData(player, DataHandler.PLAYER_DATA).getGeckoPlayer();
		}
		
        if (geckoPlayer != null) {
            return geckoPlayer.controller;
        }
		
        return null;
	}

	/** {@link GeckoRenderPlayer} in third person, {@link GeckoFirstPersonRenderer} in first person. */
	public Object getPlayerRenderer() {
		return renderer;
	}

	public MowzieGeoModel<GeckoPlayer> getModel() {
		return model;
	}

	public abstract String getControllerName();

	public abstract Perspective getPerspective();

	public abstract void setup(Player player);

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}

	public static class GeckoPlayerFirstPerson extends GeckoPlayer {
		public GeckoPlayerFirstPerson(Player player) {
			super(player);
		}

		@Override
		public String getControllerName() {
			return FIRST_PERSON_CONTROLLER_NAME;
		}

		@Override
		public Perspective getPerspective() {
			return Perspective.FIRST_PERSON;
		}

		@Override
		public void setup(Player player) {
			ModelGeckoPlayerFirstPerson modelGeckoPlayer = new ModelGeckoPlayerFirstPerson();
			model = modelGeckoPlayer;
			renderer = new GeckoFirstPersonRenderer(modelGeckoPlayer);
			GeckoFirstPersonRenderer.GECKO_PLAYER_FIRST_PERSON = this;
		}
	}

	public static class GeckoPlayerThirdPerson extends GeckoPlayer {
		public static GeckoRenderPlayer GECKO_RENDERER_THIRD_PERSON_NORMAL;
		public static ModelGeckoPlayerThirdPerson GECKO_MODEL_THIRD_PERSON_NORMAL;
		public static GeckoRenderPlayer GECKO_RENDERER_THIRD_PERSON_SLIM;
		public static ModelGeckoPlayerThirdPerson GECKO_MODEL_THIRD_PERSON_SLIM;

		protected GeckoRenderPlayer rendererSlim;
		protected MowzieGeoModel<GeckoPlayer> modelSlim;

		public GeckoPlayerThirdPerson(Player player) {
			super(player);
		}

		@Override
		public String getControllerName() {
			return THIRD_PERSON_CONTROLLER_NAME;
		}

		@Override
		public Perspective getPerspective() {
			return Perspective.THIRD_PERSON;
		}

		@Override
		public void setup(Player player) {
			model = GECKO_MODEL_THIRD_PERSON_NORMAL;
			renderer = GECKO_RENDERER_THIRD_PERSON_NORMAL;
			modelSlim = GECKO_MODEL_THIRD_PERSON_SLIM;
			rendererSlim = GECKO_RENDERER_THIRD_PERSON_SLIM;
		}

		public boolean isPlayerSlim() {
			return ((AbstractClientPlayer) getPlayer()).getSkin().model() == PlayerModelType.SLIM;
		}

		@Override
		public MowzieGeoModel<GeckoPlayer> getModel() {
			return isPlayerSlim() ? modelSlim : model;
		}

		@Override
		public GeckoRenderPlayer getPlayerRenderer() {
			return isPlayerSlim() ? rendererSlim : (GeckoRenderPlayer) renderer;
		}

		/** Called when vanilla builds the player renderers. GeckoPlayers created earlier keep the old ones, as upstream. */
		public static void initRenderer(EntityRendererProvider.Context context) {
			GECKO_MODEL_THIRD_PERSON_NORMAL = new ModelGeckoPlayerThirdPerson();
			GECKO_MODEL_THIRD_PERSON_SLIM = new ModelGeckoPlayerThirdPerson();
			GECKO_MODEL_THIRD_PERSON_SLIM.setUseSmallArms(true);

			GECKO_RENDERER_THIRD_PERSON_NORMAL = new GeckoRenderPlayer(context, false, GECKO_MODEL_THIRD_PERSON_NORMAL);
			GECKO_RENDERER_THIRD_PERSON_SLIM = new GeckoRenderPlayer(context, true, GECKO_MODEL_THIRD_PERSON_SLIM);
		}
	}
}