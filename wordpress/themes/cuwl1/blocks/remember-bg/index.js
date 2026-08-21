// Registers the decorative background block in the WordPress editor.
( function ( blocks, blockEditor, element, i18n ) {
	let registerBlockType = blocks.registerBlockType;
	let useBlockProps = blockEditor.useBlockProps;
	let createElement = element.createElement;
	let translate = i18n.__;

	registerBlockType( 'cuwl1/remember-bg', {
		apiVersion: 3,
		title: translate( 'CUWL Remember BG', 'cuwl1' ),
		description: translate(
			'Displays the global CUWL decorative background on the live page.',
			'cuwl1'
		),
		category: 'design',
		icon: 'format-image',
		supports: {
			html: false,
			multiple: false,
			reusable: false,
		},
		// Renders a preview of the decorative background in the editor.
		edit: function () {
			let blockProps = useBlockProps( {
				className: 'cuwl1-remember-bg-preview',
			} );

			return createElement(
				'div',
				blockProps,
				createElement(
					'div',
					{ className: 'cuwl1-block-editor-label' },
					translate( 'CUWL Remember BG', 'cuwl1' )
				),
				createElement( 'div', {
					className: 'cuwl1-remember-bg-preview-canvas',
				} ),
				createElement(
					'p',
					{ className: 'cuwl1-remember-bg-preview-description' },
					translate(
						'This background will be visible in the live page.',
						'cuwl1'
					)
				)
			);
		},
		// Delegates front-end rendering to the server-side block callback.
		save: function () {
			return null;
		},
	} );
} )(
	window.wp.blocks,
	window.wp.blockEditor,
	window.wp.element,
	window.wp.i18n
);
