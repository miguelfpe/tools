<?php

if ( ! defined( 'ABSPATH' ) ) {
	exit;
}

/** Sets up the theme features, translations, and editor stylesheet. */
function cuwl1_setup(): void {
	load_theme_textdomain( 'cuwl1', get_template_directory() . '/languages' );
	add_theme_support( 'wp-block-styles' );
	add_theme_support( 'editor-styles' );
	add_editor_style( 'style.css' );
	add_theme_support( 'responsive-embeds' );
	add_theme_support( 'custom-logo' );
	add_theme_support( 'customize-selective-refresh-widgets' );
}
add_action( 'after_setup_theme', 'cuwl1_setup' );

/** Adds the WordPress Customizer shortcut to the Appearance menu. */
function cuwl1_add_customize_menu(): void {
	add_submenu_page(
		'themes.php',
		__( 'Customize', 'cuwl1' ),
		__( 'Customize', 'cuwl1' ),
		'edit_theme_options',
		'customize.php'
	);
}
add_action( 'admin_menu', 'cuwl1_add_customize_menu', 50 );

/** Enqueues the main theme stylesheet on public pages. */
function cuwl1_enqueue_styles(): void {
	wp_enqueue_style(
		'cuwl1-style',
		get_stylesheet_uri(),
		array(),
		wp_get_theme()->get( 'Version' )
	);
}
add_action( 'wp_enqueue_scripts', 'cuwl1_enqueue_styles' );

/** Retrieves the sanitized visual decoration variant for the site. */
function cuwl1_get_site_decoration_variant(): string {
	$variant = apply_filters( 'cuwl1_site_decoration_variant', 'default' );

	return sanitize_html_class( (string) $variant, 'default' );
}

/** Builds a theme asset URL with the current theme version for cache invalidation. */
function cuwl1_get_versioned_theme_asset_url( string $asset_path ): string {
	$theme_version = wp_get_theme()->get( 'Version' );

	return get_theme_file_uri( $asset_path ) . '?ver=' . rawurlencode( (string) $theme_version );
}

/** Renders a decorative background block with versioned image URLs, constrained corners, and a canvas color. */
function cuwl1_render_site_decoration_block( string $variant, string $background_color, array $image_paths, array $corner_max_widths ): string {
	return sprintf(
		'<style>body { background-color: %1$s; }.cuwl1-site-decoration--%2$s { --cuwl1-footer-center-image: url("%3$s"); --cuwl1-footer-left-image: url("%4$s"); --cuwl1-footer-right-image: url("%5$s"); --cuwl1-header-center-image: url("%6$s"); --cuwl1-header-left-image: url("%7$s"); --cuwl1-header-right-image: url("%8$s"); --cuwl1-footer-left-max-width: %9$s; --cuwl1-footer-right-max-width: %10$s; --cuwl1-header-left-max-width: %11$s; --cuwl1-header-right-max-width: %12$s; }</style><div class="cuwl1-site-decoration cuwl1-site-decoration--%2$s" aria-hidden="true"><div class="cuwl1-header-decoration"></div><div class="cuwl1-footer-decoration"></div></div>',
		esc_attr( $background_color ),
		esc_attr( $variant ),
		esc_url( cuwl1_get_versioned_theme_asset_url( $image_paths['footer_center'] ) ),
		esc_url( cuwl1_get_versioned_theme_asset_url( $image_paths['footer_left'] ) ),
		esc_url( cuwl1_get_versioned_theme_asset_url( $image_paths['footer_right'] ) ),
		esc_url( cuwl1_get_versioned_theme_asset_url( $image_paths['header_center'] ) ),
		esc_url( cuwl1_get_versioned_theme_asset_url( $image_paths['header_left'] ) ),
		esc_url( cuwl1_get_versioned_theme_asset_url( $image_paths['header_right'] ) ),
		esc_attr( $corner_max_widths['footer_left'] ),
		esc_attr( $corner_max_widths['footer_right'] ),
		esc_attr( $corner_max_widths['header_left'] ),
		esc_attr( $corner_max_widths['header_right'] )
	);
}

/** Renders the decorative background and its canvas color for the Remember Background block. */
function cuwl1_render_remember_bg_block(): string {
	$variant = cuwl1_get_site_decoration_variant();

	return cuwl1_render_site_decoration_block(
		$variant,
		'#ffeed9',
		array(
			'footer_center' => 'assets/images/backgrounds/remember-bg/foot-bg-650x250.png',
			'footer_left' => 'assets/images/backgrounds/remember-bg/foot-corner-L-400x200.png',
			'footer_right' => 'assets/images/backgrounds/remember-bg/foot-corner-R-320x200.png',
			'header_center' => 'assets/images/backgrounds/remember-bg/header-bg-gradient-50x250.png',
			'header_left' => 'assets/images/backgrounds/remember-bg/header-corner-L-330x300.png',
			'header_right' => 'assets/images/backgrounds/remember-bg/header-corner-R-390x300.png',
		),
		array(
			'footer_left' => '401px',
			'footer_right' => '317px',
			'header_left' => '329px',
			'header_right' => '388px',
		)
	);
}

/** Renders the decorative background and its canvas color for the Heaven Background block. */
function cuwl1_render_heaven_bg_block(): string {
	return cuwl1_render_site_decoration_block(
		'heaven',
		'#743ef8',
		array(
			'footer_center' => 'assets/images/backgrounds/heaven-bg/foot-bg.png',
			'footer_left' => 'assets/images/backgrounds/heaven-bg/foot-corner-L.png',
			'footer_right' => 'assets/images/backgrounds/heaven-bg/foot-corner-R.png',
			'header_center' => 'assets/images/backgrounds/heaven-bg/header-bg-gradient.png',
			'header_left' => 'assets/images/backgrounds/heaven-bg/header-corner-L.png',
			'header_right' => 'assets/images/backgrounds/heaven-bg/header-corner-R.png',
		),
		array(
			'footer_left' => '474px',
			'footer_right' => '288px',
			'header_left' => '561px',
			'header_right' => '10px',
		)
	);
}

/** Registers the theme's custom blocks and their editor assets. */
function cuwl1_register_blocks(): void {
	$theme_version = wp_get_theme()->get( 'Version' );
	$top_bar_directory = get_template_directory() . '/blocks/top-bar';
	$top_bar_uri = get_template_directory_uri() . '/blocks/top-bar';
	$remember_bg_directory = get_template_directory() . '/blocks/remember-bg';
	$remember_bg_uri = get_template_directory_uri() . '/blocks/remember-bg';
	$heaven_bg_directory = get_template_directory() . '/blocks/heaven-bg';
	$heaven_bg_uri = get_template_directory_uri() . '/blocks/heaven-bg';

	wp_register_script(
		'cuwl1-top-bar-editor',
		$top_bar_uri . '/index.js',
		array( 'wp-block-editor', 'wp-blocks', 'wp-element', 'wp-i18n' ),
		$theme_version,
		true
	);

	wp_register_style(
		'cuwl1-top-bar-style',
		$top_bar_uri . '/style.css',
		array(),
		$theme_version
	);

	wp_register_style(
		'cuwl1-top-bar-editor-style',
		$top_bar_uri . '/editor.css',
		array( 'cuwl1-top-bar-style' ),
		$theme_version
	);

	wp_register_script(
		'cuwl1-remember-bg-editor',
		$remember_bg_uri . '/index.js',
		array( 'wp-block-editor', 'wp-blocks', 'wp-element', 'wp-i18n' ),
		$theme_version,
		true
	);

	wp_register_style(
		'cuwl1-remember-bg-editor-style',
		$remember_bg_uri . '/editor.css',
		array(),
		$theme_version
	);

	wp_register_script(
		'cuwl1-heaven-bg-editor',
		$heaven_bg_uri . '/index.js',
		array( 'wp-block-editor', 'wp-blocks', 'wp-element', 'wp-i18n' ),
		$theme_version,
		true
	);

	wp_register_style(
		'cuwl1-heaven-bg-editor-style',
		$heaven_bg_uri . '/editor.css',
		array(),
		$theme_version
	);

	register_block_type( $top_bar_directory );
	register_block_type(
		$heaven_bg_directory,
		array(
			'render_callback' => 'cuwl1_render_heaven_bg_block',
		)
	);
	register_block_type(
		$remember_bg_directory,
		array(
			'render_callback' => 'cuwl1_render_remember_bg_block',
		)
	);
}
add_action( 'init', 'cuwl1_register_blocks' );
