package com.safetyhub.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PostRevisionTagMapper {
    @Insert("INSERT INTO post_revision_tags (revision_id, tag_id) VALUES (#{revisionId}, #{tagId})")
    int insertLink(@Param("revisionId") Long revisionId, @Param("tagId") Long tagId);

    @Delete("DELETE FROM post_revision_tags WHERE revision_id = #{revisionId}")
    int deleteByRevision(Long revisionId);

    @Select("""
            SELECT t.name FROM tags t
            JOIN post_revision_tags prt ON prt.tag_id = t.id
            WHERE prt.revision_id = #{revisionId}
            ORDER BY t.name
            """)
    List<String> names(Long revisionId);
}
