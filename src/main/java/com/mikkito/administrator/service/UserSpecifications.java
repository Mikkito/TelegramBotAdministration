package com.mikkito.administrator.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Expression;

import com.mikkito.administrator.dto.UserFilterDto;
import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.mailing.domain.RecipientCriteria;

public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> byFilter(UserFilterDto filter) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // 1. ФИО
            if (filter.fio() != null && !filter.fio().isBlank()) {
                String like = "%" + filter.fio().toLowerCase() + "%";

                Expression<String> fullName = cb.lower(
                        cb.concat(
                                cb.concat(root.get("lastName"), " "),
                                root.get("firstName")
                        )
                );

                predicates.add(cb.like(fullName, like));
            }

            // 2. Email
            if (filter.email() != null && !filter.email().isBlank()) {
                predicates.add(
                        cb.equal(
                                cb.lower(root.get("email")),
                                filter.email().toLowerCase()
                        )
                );
            }

            // 3. Роль
            if (filter.role() != null) {
                predicates.add(
                        cb.equal(root.get("role"), filter.role())
                );
            }

            // 4. Telegram name
            if (filter.tgName() != null && !filter.tgName().isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("tgName")),
                                "%" + filter.tgName().toLowerCase() + "%"
                        )
                );
            }

            // 5. Telegram ID
            if (filter.tgId() != null) {
                predicates.add(
                        cb.equal(root.get("tgId"), filter.tgId())
                );
            }

            // 6. Телефон
            if (filter.phoneNumber() != null && !filter.phoneNumber().isBlank()) {
                predicates.add(
                        cb.like(
                                root.get("phoneNumber"),
                                "%" + filter.phoneNumber() + "%"
                        )
                );
            }

            // 7. Направление обучения
            if (filter.direction() != null && !filter.direction().isBlank()) {
                predicates.add(
                        cb.equal(root.get("direction"), filter.direction())
                );
            }

            // 8. Флаг "заявка отозвана"
            if (filter.applicationRevoked() != null) {
                predicates.add(
                        cb.equal(
                                root.get("applicationRevoked"),
                                filter.applicationRevoked()
                        )
                );
            }

            // 9. Дата (activeAt)
            if (filter.date() != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("activeAt"),
                                filter.date()
                        )
                );
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
    public static Specification<User> byRecipientCriteria(RecipientCriteria c) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (c.getRoles() != null && !c.getRoles().isEmpty()) {
                predicates.add(root.get("role").in(c.getRoles()));
            }

            if (c.getDirectionIds() != null && !c.getDirectionIds().isEmpty()) {
                predicates.add(root.get("direction").get("id")
                        .in(c.getDirectionIds()));
            }

            if (c.getFlowIds() != null && !c.getFlowIds().isEmpty()) {
                predicates.add(root.get("flow").get("id")
                        .in(c.getFlowIds()));
            }

            if (c.getCuratorIds() != null && !c.getCuratorIds().isEmpty()) {
                predicates.add(root.get("curator").get("id")
                        .in(c.getCuratorIds()));
            }

            if (Boolean.TRUE.equals(c.getHackathonOnly())) {
                predicates.add(cb.isTrue(root.get("hackathonParticipant")));
            }

            predicates.add(cb.notEqual(root.get("role"), "VISITOR"));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}