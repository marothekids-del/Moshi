package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.model.PresetTemplates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ProjectSortOrder {
    LAST_MODIFIED,
    NAME,
    CREATED,
    DURATION
}

enum class TemplateFilterTab {
    ALL,
    FAVORITES,
    RECENTLY_VIEWED
}

class MoshiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MoshiRepository.getInstance(application)

    val projects: StateFlow<List<ProjectEntity>> = repository.getProjectsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<TemplateEntity>> = repository.getTemplatesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedAssetCategory = MutableStateFlow("All")
    val selectedAssetCategory: StateFlow<String> = _selectedAssetCategory.asStateFlow()

    val assets: StateFlow<List<AssetEntity>> = _selectedAssetCategory
        .flatMapLatest { cat -> repository.getAssetsFlow(cat) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Search & Filter States
    private val _projectSearchQuery = MutableStateFlow("")
    val projectSearchQuery: StateFlow<String> = _projectSearchQuery.asStateFlow()

    private val _projectSortOrder = MutableStateFlow(ProjectSortOrder.LAST_MODIFIED)
    val projectSortOrder: StateFlow<ProjectSortOrder> = _projectSortOrder.asStateFlow()

    private val _templateSearchQuery = MutableStateFlow("")
    val templateSearchQuery: StateFlow<String> = _templateSearchQuery.asStateFlow()

    private val _templateFilterTab = MutableStateFlow(TemplateFilterTab.ALL)
    val templateFilterTab: StateFlow<TemplateFilterTab> = _templateFilterTab.asStateFlow()

    private val _selectedTemplateCategory = MutableStateFlow("All")
    val selectedTemplateCategory: StateFlow<String> = _selectedTemplateCategory.asStateFlow()

    init {
        // Ensure prepopulation runs on first startup if needed
        viewModelScope.launch(Dispatchers.IO) {
            val db = MoshiDatabase.getDatabase(application)
            if (db.projectDao().getCount() == 0) {
                MoshiDatabase.prepopulate(db)
            }
        }
    }

    fun setProjectSearchQuery(query: String) {
        _projectSearchQuery.value = query
    }

    fun setProjectSortOrder(order: ProjectSortOrder) {
        _projectSortOrder.value = order
    }

    fun setTemplateSearchQuery(query: String) {
        _templateSearchQuery.value = query
    }

    fun setTemplateFilterTab(tab: TemplateFilterTab) {
        _templateFilterTab.value = tab
    }

    fun setSelectedTemplateCategory(category: String) {
        _selectedTemplateCategory.value = category
    }

    fun setSelectedAssetCategory(category: String) {
        _selectedAssetCategory.value = category
    }

    fun createProject(name: String, aspectRatio: String, durationSeconds: Int, onCreated: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val created = repository.createNewProject(name, aspectRatio, durationSeconds)
            launch(Dispatchers.Main) {
                onCreated(created.id)
            }
        }
    }

    fun createProjectFromTemplate(template: TemplateEntity, onCreated: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val created = repository.createProjectFromTemplate(template)
            launch(Dispatchers.Main) {
                onCreated(created.id)
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteProject(projectId)
        }
    }

    fun toggleTemplateFavorite(templateId: String, current: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleTemplateFavorite(templateId, !current)
        }
    }

    fun toggleAssetFavorite(assetId: String, current: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleAssetFavorite(assetId, !current)
        }
    }

    fun importAsset(name: String, category: String, uriString: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val asset = AssetEntity(
                id = "asset_${System.currentTimeMillis()}",
                name = name,
                category = category,
                isFavorite = false,
                customUri = uriString,
                previewPrimaryColorHex = 0xFF7C5CFF,
                previewSecondaryColorHex = 0xFF22D3EE
            )
            repository.addCustomAsset(asset)
        }
    }
}
