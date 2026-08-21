// Registers the editable CUWL top bar block in the WordPress editor.
( function ( blocks, blockEditor, element, i18n ) {
	let registerBlockType = blocks.registerBlockType;
	let InnerBlocks = blockEditor.InnerBlocks;
	let useBlockProps = blockEditor.useBlockProps;
	let createElement = element.createElement;
	let translate = i18n.__;

	registerBlockType( 'cuwl1/top-bar', {
		apiVersion: 3,
		title: translate( 'CUWL Top Bar', 'cuwl1' ),
		description: translate(
			'A visual container for the CUWL top bar.',
			'cuwl1'
		),
		category: 'design',
		icon: 'align-wide',
		supports: {
			align: [ 'wide', 'full' ],
			html: false,
		},
		// Renders the top bar and its nested blocks in the editor.
		edit: function () {
			let blockProps = useBlockProps( {
				className: 'cuwl1-top-bar',
			} );

			return createElement(
				'div',
				blockProps,
				createElement(
					'div',
					{ className: 'cuwl1-block-editor-label' },
					translate( 'CUWL Top Bar', 'cuwl1' )
				),
				createElement(
					'div',
					{ className: 'cuwl1-top-bar-content' },
					createElement( InnerBlocks )
				)
			);
		},
		// Saves the top bar wrapper and its nested blocks for the front end.
		save: function () {
			let blockProps = useBlockProps.save( {
				className: 'cuwl1-top-bar',
			} );

			return createElement(
				'div',
				blockProps,
				createElement(
					'div',
					{ className: 'cuwl1-top-bar-content' },
					createElement( InnerBlocks.Content )
				)
			);
		},
	} );
} )(
	window.wp.blocks,
	window.wp.blockEditor,
	window.wp.element,
	window.wp.i18n
);
