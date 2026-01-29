package rentmycar.app.data.mapper

import rentmycar.app.data.dto.UserDto
import rentmycar.app.domain.model.User

class UserMapper {
    fun toDomain(dto: UserDto): User = User(
        id = dto.id,
        username = dto.username,
        email = dto.email,
        bonusPoints = dto.bonusPoints,
        role = dto.role
    )
}
