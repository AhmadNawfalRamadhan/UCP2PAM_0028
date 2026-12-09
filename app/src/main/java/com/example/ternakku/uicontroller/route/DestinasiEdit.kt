package com.example.ternakku.uicontroller.route

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit"
    override val judul = "Edit Hewan"
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"
}