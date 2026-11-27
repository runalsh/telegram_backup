/* Telegram_Backup
 * Copyright (C) 2016 Fabian Schlenz
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>. */

package de.fabianonline.telegram_backup

import com.github.badoualy.telegram.api.TelegramClient
import com.github.badoualy.telegram.tl.api.auth.TLSentCode
import com.github.badoualy.telegram.tl.api.auth.TLAuthorization
import com.github.badoualy.telegram.tl.api.TLUser
import com.github.badoualy.telegram.tl.api.TLUserFull
import com.github.badoualy.telegram.tl.api.TLInputUserSelf
import com.github.badoualy.telegram.tl.api.account.TLPassword
import com.github.badoualy.telegram.tl.exception.RpcErrorException
import com.github.badoualy.telegram.tl.core.TLBytes

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.io.IOException
import java.io.File

import org.slf4j.LoggerFactory
import org.slf4j.Logger

interface IUserManager {
	val id: Int
	val phone: String
	val userString: String
		get() = toString()
}

class UserManager(val client: TelegramClient) : IUserManager {
	val tl_user: TLUser
	val logger = LoggerFactory.getLogger(UserManager::class.java)
	override val phone: String
		get() = "+" + tl_user.getPhone()
	override val id: Int
		get() = tl_user.getId()
	override val userString: String
		get() = toString()
	
	init {
		logger.debug("Calling getFullUser")
		val full_user = client.usersGetFullUser(TLInputUserSelf())
		tl_user = full_user.getUser().getAsUser()
	}

	override fun toString(): String {
		val sb = StringBuilder()
		sb.append(tl_user.getFirstName() ?: "")
		if (tl_user.getLastName() != null) {
			sb.append(" ")
			sb.append(tl_user.getLastName())
		}
		if (tl_user.getUsername() != null) {
			sb.append(" (@")
			sb.append(tl_user.getUsername())
			sb.append(")")
		}
		return sb.toString()
	}
}

class OfflineUserManager(
	override val id: Int,
	override val phone: String,
	val firstName: String?,
	val lastName: String?,
	val username: String?
) : IUserManager {
	override val userString: String
		get() = toString()

	override fun toString(): String {
		val sb = StringBuilder()
		if (!firstName.isNullOrEmpty()) sb.append(firstName)
		if (!lastName.isNullOrEmpty()) {
			if (sb.isNotEmpty()) sb.append(" ")
			sb.append(lastName)
		}
		if (!username.isNullOrEmpty()) {
			if (sb.isNotEmpty()) sb.append(" ")
			sb.append("(@$username)")
		}
		if (sb.isEmpty()) {
			if (phone.isNotEmpty()) sb.append(phone) else sb.append("User $id")
		}
		return sb.toString()
	}
}
