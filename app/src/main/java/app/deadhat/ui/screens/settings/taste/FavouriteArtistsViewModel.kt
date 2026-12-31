package app.deadhat.ui.screens.settings.taste

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.deadhat.data.recommendation.music.FavouriteArtistCatalog
import app.deadhat.data.recommendation.music.FavouriteArtistPicker
import app.deadhat.data.recommendation.music.FavouriteArtistsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class FavouriteArtistsViewModel
    @Inject
    constructor(
        store: FavouriteArtistsStore,
        catalog: FavouriteArtistCatalog,
    ) : ViewModel() {
        val picker = FavouriteArtistPicker(viewModelScope, store, catalog)
    }
