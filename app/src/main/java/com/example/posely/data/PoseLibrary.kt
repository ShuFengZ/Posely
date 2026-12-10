package com.example.posely.data

import androidx.annotation.DrawableRes
import com.example.posely.R

/** 取景类型，显示在卡片副标题上。 */
enum class PoseCategory(val label: String) {
    PORTRAIT("人像半身"),
    FULL_BODY("全身站姿"),
}

enum class Gender(val label: String) {
    FEMALE("女生"),
    MALE("男生"),
}

/**
 * 顶部筛选。每一项都是独立快捷入口，不做组合筛选——
 * 姿势库规模还小，组合筛选会把 UI 压得太重。
 */
enum class PoseFilter(val label: String) {
    ALL("全部"),
    FEMALE("女生"),
    MALE("男生"),
    PORTRAIT("半身"),
    FULL_BODY("全身"),
}

data class Pose(
    val id: String,
    val title: String,
    val hint: String,
    val category: PoseCategory,
    val gender: Gender,
    @param:DrawableRes val imageRes: Int,
)

/**
 * 内置姿势库。
 *
 * 新增姿势只需两件事：把图片放进 res/drawable-nodpi，在这里加一条记录。
 */
object PoseLibrary {

    val poses: List<Pose> = listOf(
        // ---------- 女生 ----------
        Pose(
            id = "female_portrait_wall",
            title = "倚墙插兜",
            hint = "重心压在后脚，肩膀放松下沉，别耸肩",
            category = PoseCategory.PORTRAIT,
            gender = Gender.FEMALE,
            imageRes = R.drawable.pose_portrait_wall,
        ),
        Pose(
            id = "female_portrait_lookback",
            title = "回眸侧颜",
            hint = "下巴微收，肩线朝镜头转 45°，露出侧脸轮廓",
            category = PoseCategory.PORTRAIT,
            gender = Gender.FEMALE,
            imageRes = R.drawable.pose_portrait_lookback,
        ),
        Pose(
            id = "female_portrait_seated",
            title = "坐姿托腮",
            hint = "手肘落在膝上，脊柱别塌，脖子保持延伸",
            category = PoseCategory.PORTRAIT,
            gender = Gender.FEMALE,
            imageRes = R.drawable.pose_portrait_seated,
        ),
        Pose(
            id = "female_full_walk",
            title = "街头行走",
            hint = "前脚跟先着地，手臂自然摆动，视线看前方",
            category = PoseCategory.FULL_BODY,
            gender = Gender.FEMALE,
            imageRes = R.drawable.pose_full_walk,
        ),
        Pose(
            id = "female_full_openarms",
            title = "张臂舒展",
            hint = "胸腔打开，手臂略高于肩，手掌放松别绷紧",
            category = PoseCategory.FULL_BODY,
            gender = Gender.FEMALE,
            imageRes = R.drawable.pose_full_openarms,
        ),
        Pose(
            id = "female_full_crouch",
            title = "低蹲街拍",
            hint = "一膝抬高，手肘搭在膝上，形成稳定的三角构图",
            category = PoseCategory.FULL_BODY,
            gender = Gender.FEMALE,
            imageRes = R.drawable.pose_full_crouch,
        ),

        // ---------- 男生 ----------
        Pose(
            id = "male_wall_pockets",
            title = "靠墙插兜",
            hint = "双肩放松贴墙，双手插兜，重心压在一条腿上",
            category = PoseCategory.PORTRAIT,
            gender = Gender.MALE,
            imageRes = R.drawable.pose_male_wall_pockets,
        ),
        Pose(
            id = "male_lookback",
            title = "侧身回望",
            hint = "上身先转开，只把脸转回来，下颌微收",
            category = PoseCategory.PORTRAIT,
            gender = Gender.MALE,
            imageRes = R.drawable.pose_male_lookback,
        ),
        Pose(
            id = "male_seated",
            title = "坐姿前倾",
            hint = "手肘落在膝上，上身微微前倾，别驼背",
            category = PoseCategory.PORTRAIT,
            gender = Gender.MALE,
            imageRes = R.drawable.pose_male_seated,
        ),
        Pose(
            id = "male_walk",
            title = "街头迈步",
            hint = "前脚跟先着地，视线看前方，手臂自然摆",
            category = PoseCategory.FULL_BODY,
            gender = Gender.MALE,
            imageRes = R.drawable.pose_male_walk,
        ),
        Pose(
            id = "male_stand_pockets",
            title = "单手插兜",
            hint = "重心压一条腿，另一条腿放松，双手插兜别耸肩",
            category = PoseCategory.FULL_BODY,
            gender = Gender.MALE,
            imageRes = R.drawable.pose_male_stand_pockets,
        ),
        Pose(
            id = "male_crouch",
            title = "低蹲侧望",
            hint = "一膝抬高，前臂搭在膝上，另一只手自然撑地",
            category = PoseCategory.FULL_BODY,
            gender = Gender.MALE,
            imageRes = R.drawable.pose_male_crouch,
        ),
    )

    fun byId(id: String): Pose? = poses.firstOrNull { it.id == id }

    fun filtered(filter: PoseFilter): List<Pose> = when (filter) {
        PoseFilter.ALL -> poses
        PoseFilter.FEMALE -> poses.filter { it.gender == Gender.FEMALE }
        PoseFilter.MALE -> poses.filter { it.gender == Gender.MALE }
        PoseFilter.PORTRAIT -> poses.filter { it.category == PoseCategory.PORTRAIT }
        PoseFilter.FULL_BODY -> poses.filter { it.category == PoseCategory.FULL_BODY }
    }
}
