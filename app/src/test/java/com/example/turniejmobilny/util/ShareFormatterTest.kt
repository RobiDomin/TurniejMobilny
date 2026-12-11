package com.example.turniejmobilny.util

import com.example.turniejmobilny.data.demo.DemoDataFactory
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.domain.standings.StandingsCalculator
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ShareFormatterTest {

    @Test
    fun `formats standings and schedule into readable polish text`() {
        val zone = ZoneId.of("Europe/Warsaw")
        val demo = DemoDataFactory.create(LocalDate.of(2026, 6, 20), zone)
        val standings = StandingsCalculator().calculate(demo.teams, demo.matches)
        val teamNames = demo.teams.associate { it.id to it.name }
        val matchesWithTeams = demo.matches.map {
            MatchWithTeams(
                match = it,
                homeTeamName = teamNames.getValue(it.homeTeamId),
                awayTeamName = teamNames.getValue(it.awayTeamId)
            )
        }

        val standingsText = ShareFormatter.formatStandingsText(demo.tournament, standings)
        assertTrue(standingsText.contains("Puchar Miasta"))
        assertTrue(standingsText.contains("Tabela ligowa"))
        assertTrue(standingsText.contains("1. FC Tychy"))
        assertTrue(standingsText.contains("6 pkt"))

        val scheduleText = ShareFormatter.formatScheduleText(demo.tournament, matchesWithTeams, zone)
        assertTrue(scheduleText.contains("Terminarz"))
        assertTrue(scheduleText.contains("Boisko A"))
        assertTrue(scheduleText.contains("FC Tychy 2 : 1 Silesia FC (Rozegrany)"))
        assertTrue(scheduleText.contains("FC Tychy vs United (Zaplanowany)"))
    }
}
