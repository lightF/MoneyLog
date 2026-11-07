package com.work.service;

import com.work.domain.Category;
import com.work.domain.TransactionType;
import com.work.dto.CategoryForm;
import com.work.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 로그인 회원에게 속한 카테고리만 관리한다. */
@Service
public class CategoryService {
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public List<Category> list(Long memberId, TransactionType type) {
        return categoryMapper.findByMemberAndType(memberId, type);
    }

    /** 이름 중복을 확인한 후 세션 회원의 카테고리를 생성한다. */
    @Transactional
    public void create(Long memberId, CategoryForm form) {
        String name = form.getName().trim();
        if (categoryMapper.countDuplicateName(memberId, form.getType(), name) > 0) {
            throw new IllegalArgumentException("같은 이름의 카테고리가 이미 있습니다.");
        }
        Category category = new Category();
        category.setMemberId(memberId);
        category.setType(form.getType());
        category.setName(name);
        if (categoryMapper.insert(category) != 1) {
            throw new IllegalStateException("카테고리 등록에 실패했습니다.");
        }
    }

    /**
     * 로그인 회원이 소유한 카테고리의 이름을 수정한다.
     * 유형 변경은 기존 거래 의미가 달라질 수 있으므로 허용하지 않으며, 같은 유형의 중복 이름도 저장하지 않는다.
     *
     * @param memberId 세션에서 가져온 로그인 회원 ID
     * @param categoryId 수정할 카테고리 ID
     * @param requestedName 화면에서 입력한 새 이름
     */
    @Transactional
    public void updateName(Long memberId, Long categoryId, String requestedName) {
        String name = requestedName == null ? "" : requestedName.trim();
        if (name.isBlank() || name.length() > 40) {
            throw new IllegalArgumentException("카테고리명은 1~40자로 입력해 주세요.");
        }
        Category category = categoryMapper.findOwnedById(categoryId, memberId);
        if (category == null) {
            throw new IllegalArgumentException("카테고리를 찾을 수 없습니다.");
        }
        if (categoryMapper.countDuplicateNameExceptId(memberId, categoryId, category.getType(), name) > 0) {
            throw new IllegalArgumentException("같은 이름의 카테고리가 이미 있습니다.");
        }
        if (categoryMapper.updateName(categoryId, memberId, name) != 1) {
            throw new IllegalStateException("카테고리 수정에 실패했습니다.");
        }
    }

    /** 거래에서 사용 중이지 않은 본인 카테고리만 비활성화한다. */
    @Transactional
    public void delete(Long memberId, Long categoryId) {
        if (categoryMapper.countUsage(categoryId, memberId) > 0) {
            throw new IllegalArgumentException("사용 중인 카테고리는 삭제할 수 없습니다.");
        }
        if (categoryMapper.deactivate(categoryId, memberId) != 1) {
            throw new IllegalArgumentException("카테고리를 찾을 수 없습니다.");
        }
    }

    /** 수입·지출 저장 전에 카테고리 소유자와 유형을 검증한다. */
    public void validateOwnedCategory(Long memberId, Long categoryId, TransactionType type) {
        if (categoryId == null || categoryMapper.countOwnedCategory(categoryId, memberId, type) != 1) {
            throw new IllegalArgumentException("선택한 카테고리를 사용할 수 없습니다.");
        }
    }
}
