( function ( blocks, blockEditor, components, data, element, i18n ) {
	const { registerBlockType } = blocks;
	const { InnerBlocks, InspectorControls, useBlockProps } = blockEditor;
	const { PanelBody, TextControl } = components;
	const { useSelect } = data;
	const { createElement: el, RawHTML } = element;
	const { __ } = i18n;
	const positionAttributes = [ 'top', 'right', 'bottom', 'left' ];
	const transformAttributes = [ 'translateX', 'translateY' ];
	const layerAttributes = [ 'zIndex' ];

	const getRelativeWrapperStyle = () => ( {
		position: 'relative',
	} );

	const getAbsoluteContainerStyle = ( attributes ) => {
		const style = {
			position: 'absolute',
			transform: `translate(${ attributes.translateX || '0' }, ${ attributes.translateY || '0' })`,
		};

		positionAttributes.forEach( ( attributeName ) => {
			if ( attributes[ attributeName ] ) {
				style[ attributeName ] = attributes[ attributeName ];
			}
		} );

		if ( attributes.zIndex ) {
			style.zIndex = attributes.zIndex;
		}

		return style;
	};

	const createResponsiveContainerBlock = ( settings ) => {
		registerBlockType( settings.name, {
			apiVersion: 2,
			title: settings.title,
			description: settings.description,
			category: 'design',
			icon: settings.icon,
			supports: {
				align: [ 'wide', 'full' ],
				html: false,
			},
			edit: () => {
				const blockProps = useBlockProps( {
					className: settings.className,
				} );

				return el(
					'div',
					blockProps,
					el(
						'div',
						{ className: 'mc-blocks-editor-label' },
						settings.label
					),
					el( InnerBlocks )
				);
			},
			save: () => {
				const blockProps = useBlockProps.save( {
					className: settings.className,
				} );

				return el( 'div', blockProps, el( InnerBlocks.Content ) );
			},
		} );
	};

	createResponsiveContainerBlock( {
		name: 'mc-blocks/mobile-only',
		title: __( 'Mobile only block', 'mc-blocks' ),
		description: __(
			'Shows nested blocks only on screens up to 767px wide.',
			'mc-blocks'
		),
		label: __( 'Mobile only block', 'mc-blocks' ),
		icon: 'smartphone',
		className: 'mc-blocks-mobile-only',
	} );

	createResponsiveContainerBlock( {
		name: 'mc-blocks/desktop-only',
		title: __( 'Desktop only block', 'mc-blocks' ),
		description: __(
			'Shows nested blocks only on screens 768px wide and above.',
			'mc-blocks'
		),
		label: __( 'Desktop only block', 'mc-blocks' ),
		icon: 'desktop',
		className: 'mc-blocks-desktop-only',
	} );

	registerBlockType( 'mc-blocks/post-excerpt', {
		apiVersion: 2,
		title: __( 'Post excerpt', 'mc-blocks' ),
		description: __(
			'Displays the current post or page excerpt without a length limit.',
			'mc-blocks'
		),
		category: 'design',
		icon: 'excerpt-view',
		supports: {
			html: false,
		},
		edit: () => {
			const excerptData = useSelect(
				( select ) => {
					const editor = select( 'core/editor' );
					let editSite = null;

					try {
						editSite = select( 'core/edit-site' );
					} catch ( error ) {
						editSite = null;
					}

					const currentPostType =
						editor && editor.getCurrentPostType
							? editor.getCurrentPostType()
							: '';
					const editedSitePostType =
						editSite && editSite.getEditedPostType
							? editSite.getEditedPostType()
							: '';
					const isTemplateEditor =
						'wp_template' === currentPostType ||
						'wp_template_part' === currentPostType ||
						'wp_template' === editedSitePostType ||
						'wp_template_part' === editedSitePostType;

					if (
						isTemplateEditor ||
						! editor ||
						! editor.getEditedPostAttribute
					) {
						return {
							excerpt: '',
							isTemplateEditor: true,
						};
					}

					return {
						excerpt: editor.getEditedPostAttribute( 'excerpt' ) || '',
						isTemplateEditor: false,
					};
				},
				[]
			);
			const content = excerptData.isTemplateEditor
				? __( 'The post excerpt will be displayed here.', 'mc-blocks' )
				: excerptData.excerpt;
			const blockProps = useBlockProps( {
				className: 'mc-blocks-post-excerpt',
			} );

			return el(
				'div',
				blockProps,
				el(
					'div',
					{ className: 'mc-blocks-editor-label' },
					__( 'Post excerpt', 'mc-blocks' )
				),
				el( RawHTML, null, content )
			);
		},
		save: () => null,
	} );

	registerBlockType( 'mc-blocks/binded-content', {
		apiVersion: 2,
		title: __( 'Binded content', 'mc-blocks' ),
		description: __(
			'Displays a value from the current post meta.',
			'mc-blocks'
		),
		category: 'design',
		icon: 'admin-links',
		attributes: {
			postMetaId: {
				type: 'string',
				default: '',
			},
		},
		supports: {
			html: false,
			typography: {
				textAlign: true,
			},
		},
		edit: ( { attributes, setAttributes } ) => {
			const blockProps = useBlockProps( {
				className: 'mc-blocks-binded-content',
			} );

			return el(
				'div',
				blockProps,
				el(
					InspectorControls,
					null,
					el(
						PanelBody,
						{
							title: __( 'Binded content', 'mc-blocks' ),
							initialOpen: true,
						},
						el( TextControl, {
							label: __( 'Post meta id', 'mc-blocks' ),
							value: attributes.postMetaId,
							onChange: ( value ) =>
								setAttributes( {
									postMetaId: value,
								} ),
						} )
					)
				),
				el(
					'div',
					{ className: 'mc-blocks-editor-label' },
					__( 'Binded content', 'mc-blocks' )
				),
				el(
					'div',
					{ className: 'mc-blocks-binded-content-preview' },
					attributes.postMetaId
				)
			);
		},
		save: () => null,
	} );

	registerBlockType( 'mc-blocks/binded-link', {
		apiVersion: 2,
		title: __( 'Binded Link', 'mc-blocks' ),
		description: __(
			'Links nested blocks using a URL from the current post meta.',
			'mc-blocks'
		),
		category: 'design',
		icon: 'admin-links',
		attributes: {
			postMetaId: {
				type: 'string',
				default: '',
			},
		},
		supports: {
			html: false,
		},
		edit: ( { attributes, setAttributes } ) => {
			const blockProps = useBlockProps( {
				className: 'mc-blocks-binded-link',
			} );

			return el(
				'div',
				blockProps,
				el(
					InspectorControls,
					null,
					el(
						PanelBody,
						{
							title: __( 'Binded Link', 'mc-blocks' ),
							initialOpen: true,
						},
						el( TextControl, {
							label: __( 'Post meta id', 'mc-blocks' ),
							value: attributes.postMetaId,
							onChange: ( value ) =>
								setAttributes( {
									postMetaId: value,
								} ),
						} )
					)
				),
				el(
					'div',
					{ className: 'mc-blocks-editor-label' },
					__( 'Binded Link', 'mc-blocks' )
				),
				el( InnerBlocks )
			);
		},
		save: () => el( InnerBlocks.Content ),
	} );

	registerBlockType( 'mc-blocks/absolute-container', {
		apiVersion: 2,
		title: __( 'Absolute position block', 'mc-blocks' ),
		description: __(
			'Places nested blocks inside an absolutely positioned container.',
			'mc-blocks'
		),
		category: 'design',
		icon: 'move',
		attributes: {
			top: {
				type: 'string',
				default: '',
			},
			right: {
				type: 'string',
				default: '',
			},
			bottom: {
				type: 'string',
				default: '',
			},
			left: {
				type: 'string',
				default: '',
			},
			translateX: {
				type: 'string',
				default: '',
			},
			translateY: {
				type: 'string',
				default: '',
			},
			zIndex: {
				type: 'string',
				default: '',
			},
		},
		supports: {
			align: [ 'wide', 'full' ],
			html: false,
		},
		edit: ( { attributes, setAttributes, clientId } ) => {
			const hasInnerBlocks = useSelect(
				( select ) =>
					select( 'core/block-editor' ).getBlocks( clientId ).length > 0,
				[ clientId ]
			);
			const blockProps = useBlockProps( {
				className: 'mc-blocks-absolute-wrapper',
				style: getRelativeWrapperStyle(),
			} );
			const controls = positionAttributes.concat( transformAttributes, layerAttributes ).map( ( attributeName ) =>
				el( TextControl, {
					key: attributeName,
					label: attributeName
						.replace( 'translateX', 'translate-x' )
						.replace( 'translateY', 'translate-y' )
						.replace( 'zIndex', 'z-index' ),
					value: attributes[ attributeName ],
					onChange: ( value ) =>
						setAttributes( {
							[ attributeName ]: value,
						} ),
					placeholder:
						'zIndex' === attributeName
							? ''
							: __( 'Example: 20px, 4rem, 10%', 'mc-blocks' ),
				} )
			);

			return el(
				'div',
				blockProps,
				el(
					InspectorControls,
					null,
					el(
						PanelBody,
						{
							title: __( 'Position', 'mc-blocks' ),
							initialOpen: true,
						},
						controls
					)
				),
				el(
					'div',
					{
						className: hasInnerBlocks
							? 'mc-blocks-absolute-container'
							: 'mc-blocks-absolute-container is-empty',
						style: getAbsoluteContainerStyle( attributes ),
					},
					el( InnerBlocks )
				)
			);
		},
		save: ( { attributes } ) => {
			const blockProps = useBlockProps.save( {
				className: 'mc-blocks-absolute-wrapper',
				style: getRelativeWrapperStyle(),
			} );

			return el(
				'div',
				blockProps,
				el(
					'div',
					{
						className: 'mc-blocks-absolute-container',
						style: getAbsoluteContainerStyle( attributes ),
					},
					el( InnerBlocks.Content )
				)
			);
		},
	} );
} )(
	window.wp.blocks,
	window.wp.blockEditor,
	window.wp.components,
	window.wp.data,
	window.wp.element,
	window.wp.i18n
);
