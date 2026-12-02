package com.example.kbok.domain.player.repository;

import static com.example.kbok.domain.player.entity.QBatterStat.batterStat;
import static com.example.kbok.domain.player.entity.QPlayer.player;
import static com.example.kbok.domain.team.entity.QTeam.team;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.example.kbok.domain.player.dto.BatterDetailRow;
import com.example.kbok.domain.player.dto.BatterListItem;
import com.example.kbok.domain.player.dto.BatterSearchCondition;
import com.example.kbok.domain.player.dto.BatterSort;
import com.example.kbok.domain.player.dto.BatterStatValues;
import com.example.kbok.domain.player.ranking.BattingStandard;
import com.example.kbok.domain.player.ranking.LeagueBattingTotals;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class BatterStatQueryRepository {
    
    private final JPAQueryFactory queryFactory;

    //목록조회
    public Page<BatterListItem> search(BatterSearchCondition cond, Pageable pageable){
        List<BatterListItem> content = queryFactory
            .select(Projections.constructor(BatterListItem.class,
                player.kboPlayerId,
                player.name,
                team.name,
                batterStat.pa,
                batterStat.homeRuns,
                batterStat.avg,
                batterStat.ops,
                isQualified()
            ))
            .from(batterStat)
            .join(batterStat.player, player)
            .join(batterStat.team, team)
            .where(
                batterStat.season.eq(cond.season()),
                teamEq(cond.team()),
                nameContains(cond.name()),
                qualifiedOnly(cond.qualified())
            )
            .orderBy(orders(cond.sort()))
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize())
            .fetch();

        JPAQuery<Long> countQuery = queryFactory
            .select(batterStat.count())
            .from(batterStat)
            .join(batterStat.player, player)
            .join(batterStat.team, team)
            .where(
                batterStat.season.eq(cond.season()),
                teamEq(cond.team()),
                nameContains(cond.name()),
                qualifiedOnly(cond.qualified())
            );

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    //팀 검색 
    private BooleanExpression teamEq(String teamName){
        return StringUtils.hasText(teamName) ? team.name.eq(teamName) : null;
    }

    //이름 검색
    private BooleanExpression nameContains(String name){
        return StringUtils.hasText(name) ? player.name.contains(name) : null;
    }

    //규정타석 검색
    private BooleanExpression qualifiedOnly(Boolean qualified){
        return Boolean.TRUE.equals(qualified) ? isQualified() : null;
    }

    //정렬
    private OrderSpecifier<?> sortOrder(BatterSort sort){
        return switch (sort) {
            case OPS -> batterStat.ops.desc().nullsLast();
            case AVG -> batterStat.avg.desc().nullsLast();
            case HR -> batterStat.homeRuns.desc();
        };
    }

    //규정 선수를 위로 올리는 정렬
    private OrderSpecifier<Integer> qualifiedFirst(){
        NumberExpression<Integer> rank = new CaseBuilder()
            .when(isQualified()).then(0) // 규정타석이면 0
            .otherwise(1); // 규적타석이 아니면 1

        return rank.asc();
    }

    //시즌 조회
    public List<BatterStatValues> findSeasonValues(Integer season) {
        return queryFactory
                .select(Projections.constructor(BatterStatValues.class,
                        batterStat.pa,
                        batterStat.avg, batterStat.obp, batterStat.slg,
                        batterStat.ops, batterStat.homeRuns))
                .from(batterStat)
                .where(batterStat.season.eq(season))
                .fetch();
    }

    //리그 평균 조회
    public LeagueBattingTotals findLeagueTotals(Integer season){
        return queryFactory
            .select(Projections.constructor(LeagueBattingTotals.class, 
                batterStat.hits.sum().longValue(),
                batterStat.ab.sum().longValue(),
                batterStat.bb.sum().longValue(),
                batterStat.hbp.sum().longValue(),
                batterStat.sf.sum().longValue(),
                batterStat.totalBases.sum().longValue()))
            .from(batterStat)
            .where(batterStat.season.eq(season))
            .fetchOne();
    }

    //상세조회
    public BatterDetailRow findDetail(String kboPlayerId, Integer season){
        return queryFactory
            .select(Projections.constructor(BatterDetailRow.class,
                player.kboPlayerId, player.name, team.name, player.position,
                batterStat.pa, batterStat.avg, batterStat.obp, batterStat.slg,
                batterStat.ops, batterStat.homeRuns))
            .from(batterStat)
            .join(batterStat.player, player)
            .join(batterStat.team, team)
            .where(
                player.kboPlayerId.eq(kboPlayerId),
                batterStat.season.eq(season)
            )
            .fetchOne();
    }

    //규정타석 달성 확인
    private BooleanExpression isQualified() {
        return batterStat.pa.goe(BattingStandard.QUALIFIED_PA);
    }

    //정렬
    private OrderSpecifier<?>[] orders(BatterSort sort) {
        List<OrderSpecifier<?>> orders = new ArrayList<>();
        if (sort.isRateStat()) {
            orders.add(qualifiedFirst());
        }
        orders.add(sortOrder(sort));
        orders.add(batterStat.id.asc());
        return orders.toArray(OrderSpecifier[]::new);
    }
}
