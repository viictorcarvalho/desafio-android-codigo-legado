package com.picpay.desafio.android.data.mapper

import com.picpay.desafio.android.data.local.UserEntity
import com.picpay.desafio.android.data.remote.UserDTO
import com.picpay.desafio.android.domain.model.User

fun UserDTO.toEntity() = UserEntity(id = id, img = img, name = name, username = username)
fun UserEntity.toDomain() = User(id = id, img = img, name = name, username = username)