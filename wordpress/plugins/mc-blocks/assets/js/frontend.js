( function () {
	let overlay = null;

	let hideInitialOverlay = function () {
		overlay = document.querySelector( '.mc-blocks-page-transition-overlay' );

		if ( ! overlay || ! overlay.classList.contains( 'is-page-enter' ) ) {
			return;
		}

		window.requestAnimationFrame( function () {
			overlay.classList.remove( 'is-visible' );

			window.setTimeout( function () {
				if ( overlay ) {
					overlay.classList.add( 'is-hidden' );
				}
			}, 500 );
		} );
	};

	let showTransitionOverlay = function () {
		if ( ! overlay ) {
			overlay = document.querySelector( '.mc-blocks-page-transition-overlay' );
		}

		if ( ! overlay ) {
			overlay = document.createElement( 'div' );
			overlay.className = 'mc-blocks-page-transition-overlay is-hidden';

			if ( window.mcBlocksSettings && window.mcBlocksSettings.loadingIconSrc ) {
				let image = document.createElement( 'img' );
				image.className = 'mc-blocks-page-transition-icon';
				image.src = window.mcBlocksSettings.loadingIconSrc;
				image.alt = '';
				overlay.appendChild( image );
			}

			document.body.appendChild( overlay );
		}

		overlay.classList.remove( 'is-page-enter' );
		overlay.classList.remove( 'is-hidden' );
		overlay.offsetWidth;
		overlay.classList.add( 'is-visible' );
	};

	if ( 'loading' === document.readyState ) {
		document.addEventListener( 'DOMContentLoaded', hideInitialOverlay );
	} else {
		hideInitialOverlay();
	}

	window.addEventListener( 'pageshow', hideInitialOverlay );
	window.addEventListener( 'beforeunload', showTransitionOverlay );
} )();
