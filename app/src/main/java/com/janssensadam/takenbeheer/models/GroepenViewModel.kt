package com.janssensadam.takenbeheer.models

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.janssensadam.takenbeheer.network.Group

class GroepenViewModel : ViewModel() {
    var groups by mutableStateOf(listOf<Group>())
        private set

    fun updateGroups(groups: List<Group>) {
        this.groups = groups
    }

    fun addGroup(group: Group) {
        groups = groups + group
    }
}
