package tech.guitar.auth.mapper;

import tech.guitar.auth.domain.Password;
import tech.guitar.auth.entity.PasswordEntity;

public class PasswordMapper {
  public static Password toDomain(PasswordEntity passwordEntity) {
    return new Password()
        .setId(passwordEntity.getId())
        .setUser(UserMapper.toDomain(passwordEntity.getUser()))
        .setPassword(passwordEntity.getPasswordHash())
        .setUpdatedAt(passwordEntity.getUpdatedAt());
  }

  public static PasswordEntity toEntity(Password password) {
    return new PasswordEntity()
        .setId(password.getId())
        .setUser(UserMapper.toEntity(password.getUser()))
        .setPasswordHash(password.getPassword())
        .setUpdatedAt(password.getUpdatedAt());
  }
}
