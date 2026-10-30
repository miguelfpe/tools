<?php
/**
 * Plugin Name: MicroCodesMe Blocks
 * Plugin URI: https://microcodes.me/
 * Description: This is an ad-hoc plugin developed for projects in charge of MicroCodes.me. It is not published on the oficial WP Plugins catalog. You can still get in touch with us if you have doubts at contact@microcodes.me.
 * Version: 1.0.17
 * Requires at least: 7.0
 * Requires PHP: 7.4
 * Author: MicroCodes.Me
 * Author URI: https://microcodes.me/
 * Text Domain: mc-blocks
 *
 * @package MicroCodesMe_Blocks
 */

if ( ! defined( 'ABSPATH' ) ) {
	exit;
}

/**
 * Registers the editor script and styles used by the custom blocks.
 */
function mc_blocks_register_assets() {
	$asset_version = '1.0.17';

	wp_register_script(
		'mc-blocks-editor',
		plugins_url( 'assets/js/blocks.js', __FILE__ ),
		array( 'wp-blocks', 'wp-block-editor', 'wp-components', 'wp-data', 'wp-element', 'wp-i18n' ),
		$asset_version,
		true
	);

	wp_register_script(
		'mc-blocks-frontend',
		plugins_url( 'assets/js/frontend.js', __FILE__ ),
		array(),
		$asset_version,
		true
	);

	wp_register_style(
		'mc-blocks-style',
		plugins_url( 'assets/css/style.css', __FILE__ ),
		array(),
		$asset_version
	);

	wp_register_style(
		'mc-blocks-editor-style',
		plugins_url( 'assets/css/editor.css', __FILE__ ),
		array(),
		$asset_version
	);

	wp_register_style(
		'mc-blocks-admin-style',
		plugins_url( 'assets/css/admin.css', __FILE__ ),
		array(),
		$asset_version
	);
}
add_action( 'init', 'mc_blocks_register_assets' );

/**
 * Gets the current post excerpt without applying length limits.
 *
 * @return string
 */
function mc_blocks_get_current_post_excerpt() {
	$post_id = 0;

	$post_id = get_the_ID();

	if ( ! $post_id ) {
		return '';
	}

	$excerpt = get_post_field( 'post_excerpt', $post_id );

	if ( '' === $excerpt ) {
		return '';
	}

	return nl2br( wp_kses_post( $excerpt ), false );
}

/**
 * Replaces the saved placeholder with the current post excerpt on the frontend.
 *
 * @param string $block_content Rendered block content.
 * @param array  $block         Parsed block data.
 * @return string
 */
function mc_blocks_render_post_excerpt_block( $block_content, $block ) {
	if ( ! isset( $block['blockName'] ) || 'mc-blocks/post-excerpt' !== $block['blockName'] ) {
		return $block_content;
	}

	return mc_blocks_get_current_post_excerpt();
}
add_filter( 'render_block', 'mc_blocks_render_post_excerpt_block', 10, 2 );

function mc_blocks_render_binded_content_block( $block_content, $block ) {
	if ( ! isset( $block['blockName'] ) || 'mc-blocks/binded-content' !== $block['blockName'] ) {
		return $block_content;
	}

	$post_meta_id = isset( $block['attrs']['postMetaId'] ) ? $block['attrs']['postMetaId'] : '';

	if ( ! is_string( $post_meta_id ) || '' === $post_meta_id ) {
		return '<div class="wp-block-mc-blocks-binded-content"></div>';
	}

	$post_id = get_the_ID();

	if ( ! $post_id ) {
		return '<div class="wp-block-mc-blocks-binded-content"></div>';
	}

	$post_meta_value = get_post_meta( $post_id, $post_meta_id, true );
	$text_alignment = isset( $block['attrs']['style']['typography']['textAlign'] ) ? $block['attrs']['style']['typography']['textAlign'] : '';
	$wrapper_class = 'wp-block-mc-blocks-binded-content';

	if ( in_array( $text_alignment, array( 'left', 'center', 'right' ), true ) ) {
		$wrapper_class .= ' has-text-align-' . $text_alignment;
	}

	return '<div class="' . esc_attr( $wrapper_class ) . '">' . esc_html( $post_meta_value ) . '</div>';
}
add_filter( 'render_block', 'mc_blocks_render_binded_content_block', 10, 2 );

function mc_blocks_render_binded_link_block( $block_content, $block ) {
	if ( ! isset( $block['blockName'] ) || 'mc-blocks/binded-link' !== $block['blockName'] ) {
		return $block_content;
	}

	$post_meta_id = isset( $block['attrs']['postMetaId'] ) ? $block['attrs']['postMetaId'] : '';
	$url = '';

	if ( is_string( $post_meta_id ) && '' !== $post_meta_id ) {
		$post_id = get_the_ID();

		if ( $post_id ) {
			$post_meta_value = get_post_meta( $post_id, $post_meta_id, true );
			$url = is_string( $post_meta_value ) ? $post_meta_value : '';
		}
	}

	return '<div class="wp-block-mc-blocks-binded-link"><a href="' . esc_attr( $url ) . '">' . $block_content . '</a></div>';
}
add_filter( 'render_block', 'mc_blocks_render_binded_link_block', 10, 2 );

/**
 * Keeps the excerpt block available when a theme uses an explicit block allowlist.
 *
 * @param bool|string[] $allowed_block_types Allowed block types.
 * @return bool|string[]
 */
function mc_blocks_allow_post_excerpt_block( $allowed_block_types ) {
	if ( is_array( $allowed_block_types ) && ! in_array( 'mc-blocks/post-excerpt', $allowed_block_types, true ) ) {
		$allowed_block_types[] = 'mc-blocks/post-excerpt';
	}

	if ( is_array( $allowed_block_types ) && ! in_array( 'mc-blocks/binded-content', $allowed_block_types, true ) ) {
		$allowed_block_types[] = 'mc-blocks/binded-content';
	}

	if ( is_array( $allowed_block_types ) && ! in_array( 'mc-blocks/binded-link', $allowed_block_types, true ) ) {
		$allowed_block_types[] = 'mc-blocks/binded-link';
	}

	return $allowed_block_types;
}
add_filter( 'allowed_block_types_all', 'mc_blocks_allow_post_excerpt_block' );

function mc_blocks_render_page_transition_overlay() {
	if ( is_admin() ) {
		return;
	}

	if ( 'FADE' !== get_option( 'mc_blocks_page_transition', '' ) ) {
		return;
	}

	$loading_icon_src = get_option( 'mc_blocks_loading_icon_src', '' );

	$GLOBALS['mc_blocks_page_transition_overlay_rendered'] = true;
	echo '<div class="mc-blocks-page-transition-overlay is-visible is-page-enter">';

	if ( $loading_icon_src ) {
		echo '<img class="mc-blocks-page-transition-icon" src="' . esc_url( $loading_icon_src ) . '" alt="">';
	}

	echo '</div>';
}
add_action( 'wp_body_open', 'mc_blocks_render_page_transition_overlay' );

function mc_blocks_render_page_transition_overlay_fallback() {
	if ( ! empty( $GLOBALS['mc_blocks_page_transition_overlay_rendered'] ) ) {
		return;
	}

	mc_blocks_render_page_transition_overlay();
}
add_action( 'wp_footer', 'mc_blocks_render_page_transition_overlay_fallback' );

function mc_blocks_sanitize_page_transition( $value ) {
	if ( 'FADE' === $value ) {
		return 'FADE';
	}

	return '';
}

function mc_blocks_sanitize_force_excerpt_for_pages( $value ) {
	if ( 'true' === $value ) {
		return 'true';
	}

	return 'false';
}

function mc_blocks_sanitize_color( $value ) {
	$color = sanitize_hex_color( $value );

	if ( $color ) {
		return $color;
	}

	return '';
}

function mc_blocks_register_settings() {
	register_setting(
		'mc_blocks_settings',
		'mc_blocks_page_transition',
		array(
			'type'              => 'string',
			'sanitize_callback' => 'mc_blocks_sanitize_page_transition',
			'default'           => '',
		)
	);

	register_setting(
		'mc_blocks_settings',
		'mc_blocks_loading_icon_src',
		array(
			'type'              => 'string',
			'sanitize_callback' => 'esc_url_raw',
			'default'           => '',
		)
	);

	register_setting(
		'mc_blocks_settings',
		'mc_blocks_transition_color',
		array(
			'type'              => 'string',
			'sanitize_callback' => 'mc_blocks_sanitize_color',
			'default'           => '',
		)
	);

	register_setting(
		'mc_blocks_settings',
		'mc_blocks_force_excerpt_for_pages',
		array(
			'type'              => 'string',
			'sanitize_callback' => 'mc_blocks_sanitize_force_excerpt_for_pages',
			'default'           => 'false',
		)
	);
}
add_action( 'admin_init', 'mc_blocks_register_settings' );

function mc_blocks_enable_page_excerpt_support() {
	$force_excerpt_for_pages = get_option( 'mc_blocks_force_excerpt_for_pages', 'false' );

	if ( 'true' !== $force_excerpt_for_pages ) {
		return;
	}

	add_post_type_support( 'page', 'excerpt' );
}
add_action( 'init', 'mc_blocks_enable_page_excerpt_support' );

function mc_blocks_register_settings_page() {
	add_options_page(
		__( 'MicroCodesMe Blocks', 'mc-blocks' ),
		__( 'MC Blocks', 'mc-blocks' ),
		'manage_options',
		'mc-blocks',
		'mc_blocks_render_settings_page'
	);
}
add_action( 'admin_menu', 'mc_blocks_register_settings_page' );

function mc_blocks_enqueue_admin_assets( $hook_suffix ) {
	if ( 'settings_page_mc-blocks' !== $hook_suffix ) {
		return;
	}

	wp_enqueue_style( 'mc-blocks-admin-style' );
}
add_action( 'admin_enqueue_scripts', 'mc_blocks_enqueue_admin_assets' );

function mc_blocks_render_settings_page() {
	if ( ! current_user_can( 'manage_options' ) ) {
		return;
	}

	$page_transition = get_option( 'mc_blocks_page_transition', '' );
	$loading_icon_src = get_option( 'mc_blocks_loading_icon_src', '' );
	$transition_color = get_option( 'mc_blocks_transition_color', '' );
	$force_excerpt_for_pages = get_option( 'mc_blocks_force_excerpt_for_pages', 'false' );
	?>
	<div class="wrap">
		<h1><?php echo esc_html__( 'MicroCodesMe Blocks', 'mc-blocks' ); ?></h1>
		<form action="options.php" method="post">
			<?php settings_fields( 'mc_blocks_settings' ); ?>
			<div class="module-panel">
				<h2><?php echo esc_html__( 'Page transition', 'mc-blocks' ); ?></h2>
				<p class="module-description"><?php echo esc_html__( 'When Fade is enabled, the plugin prints a hidden full-screen overlay on the frontend, listens for beforeunload to show it with a 500ms fade-in up to 95% opacity, and listens for the next page ready state to hide the initial overlay with a 500ms fade-out from 95% opacity. If no loading icon src is set, no image is displayed. If no color is set, the overlay uses white.', 'mc-blocks' ); ?></p>
				<label for="mc_blocks_page_transition"><?php echo esc_html__( 'Transition', 'mc-blocks' ); ?></label>
				<select id="mc_blocks_page_transition" name="mc_blocks_page_transition">
					<option value="" <?php selected( $page_transition, '' ); ?>><?php echo esc_html__( 'None', 'mc-blocks' ); ?></option>
					<option value="FADE" <?php selected( $page_transition, 'FADE' ); ?>><?php echo esc_html__( 'Fade', 'mc-blocks' ); ?></option>
				</select>
				<label for="mc_blocks_loading_icon_src"><?php echo esc_html__( 'Loading icon src', 'mc-blocks' ); ?></label>
				<input id="mc_blocks_loading_icon_src" name="mc_blocks_loading_icon_src" type="text" value="<?php echo esc_attr( $loading_icon_src ); ?>">
				<label for="mc_blocks_transition_color"><?php echo esc_html__( 'Color', 'mc-blocks' ); ?></label>
				<input id="mc_blocks_transition_color" name="mc_blocks_transition_color" type="color" value="<?php echo esc_attr( $transition_color ? $transition_color : '#000000' ); ?>">
			</div>
			<div class="module-panel">
				<h2><?php echo esc_html__( 'General configuration', 'mc-blocks' ); ?></h2>
				<label for="mc_blocks_force_excerpt_for_pages"><?php echo esc_html__( 'Force excerpt for pages', 'mc-blocks' ); ?></label>
				<select id="mc_blocks_force_excerpt_for_pages" name="mc_blocks_force_excerpt_for_pages">
					<option value="true" <?php selected( $force_excerpt_for_pages, 'true' ); ?>><?php echo esc_html__( 'YES', 'mc-blocks' ); ?></option>
					<option value="false" <?php selected( $force_excerpt_for_pages, 'false' ); ?>><?php echo esc_html__( 'NO', 'mc-blocks' ); ?></option>
				</select>
			</div>
			<?php submit_button(); ?>
		</form>
		<div class="plugin-info">
			<p><?php echo esc_html__( 'This is an ad-hoc plugin developed for projects in charge of MicroCodes.me. It is not published on the oficial WP Plugins catalog. You can get the latest version in the following repo https://github.com/miguelfpe/tools/tree/main/wordpress/plugins/mc-blocks', 'mc-blocks' ); ?></p>
			<p><?php echo esc_html__( 'And get in touch with us if you need assistance at contact@microcodes.me.', 'mc-blocks' ); ?></p>
			<p><?php echo esc_html__( 'Main developer: Miguel Perez E', 'mc-blocks' ); ?></p>
			<p><?php echo esc_html__( 'https://microcodes.me', 'mc-blocks' ); ?></p>
			<p><?php echo esc_html__( '2026', 'mc-blocks' ); ?></p>
		</div>
	</div>
	<?php
}

/**
 * Loads the block registration script in the block editor.
 */
function mc_blocks_enqueue_editor_assets() {
	wp_enqueue_script( 'mc-blocks-editor' );
	wp_enqueue_style( 'mc-blocks-editor-style' );
}
add_action( 'enqueue_block_editor_assets', 'mc_blocks_enqueue_editor_assets' );

/**
 * Loads frontend styles for responsive block visibility.
 */
function mc_blocks_enqueue_frontend_assets() {
	$transition_color = get_option( 'mc_blocks_transition_color', '' );
	$page_transition = get_option( 'mc_blocks_page_transition', '' );

	wp_enqueue_style( 'mc-blocks-style' );

	if ( 'FADE' !== $page_transition ) {
		return;
	}

	wp_enqueue_script( 'mc-blocks-frontend' );
	wp_localize_script(
		'mc-blocks-frontend',
		'mcBlocksSettings',
		array(
			'loadingIconSrc' => get_option( 'mc_blocks_loading_icon_src', '' ),
		)
	);

	if ( $transition_color ) {
		wp_add_inline_style(
			'mc-blocks-style',
			':root { --mc-blocks-transition-color: ' . esc_html( $transition_color ) . '; }'
		);
	}
}
add_action( 'wp_enqueue_scripts', 'mc_blocks_enqueue_frontend_assets' );
