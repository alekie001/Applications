package com.visionboard.app.domain.sync

import com.visionboard.app.models.DeletedItem
import com.visionboard.app.models.StickyNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncPlanTest {

    private fun note(syncId: String, text: String, updated: Long, created: Long = 1, id: Int = 0) =
        StickyNote(text, "").also {
            it.id = id
            it.syncId = syncId
            it.createdAt = created
            it.updatedAt = updated
        }

    private fun inCloud(note: StickyNote) = CloudItem(note.syncId, note.createdAt, note.updatedAt, note)

    private fun deletedInCloud(syncId: String, at: Long) = CloudItem<StickyNote>(syncId, 1, at, null)

    private fun deletion(id: String, at: Long) = DeletedItem().apply { syncId = id; createdAt = 1; deletedAt = at }

    private fun plan(
        local: List<StickyNote> = emptyList(),
        deletions: List<DeletedItem> = emptyList(),
        cloud: List<CloudItem<StickyNote>> = emptyList()
    ) = planSync(local, deletions, cloud, { theirs, mine -> theirs.also { it.id = mine?.id ?: 0 } }, { "new-id" })

    private fun texts(notes: List<StickyNote>) = notes.map { it.content }

    @Test
    fun aNewPhoneGetsEverythingAndANewItemIsUploaded() {
        val plan = plan(local = listOf(note("a", "mine", 5)), cloud = listOf(inCloud(note("b", "theirs", 5))))

        assertEquals(listOf("theirs"), texts(plan.save))
        assertEquals(listOf("mine"), texts(plan.upload))
        assertTrue(plan.remove.isEmpty())
    }

    @Test
    fun theNewestEditWinsAndKeepsThisPhonesId() {
        val plan = plan(
            local = listOf(note("a", "old", 5, id = 7), note("b", "new", 9)),
            cloud = listOf(inCloud(note("a", "newer", 6, id = 99)), inCloud(note("b", "older", 8)))
        )

        assertEquals(listOf("newer"), texts(plan.save))
        assertEquals(7, plan.save.single().id)
        assertEquals(listOf("new"), texts(plan.upload))
    }

    @Test
    fun nothingHappensWhenBothSidesMatch() {
        val plan = plan(local = listOf(note("a", "same", 5)), cloud = listOf(inCloud(note("a", "same", 5))))

        assertTrue((plan.save + plan.upload + plan.remove).isEmpty() && plan.deleteFromCloud.isEmpty())
    }

    @Test
    fun deletionsCarryOverInBothDirections() {
        val plan = plan(
            local = listOf(note("a", "deleted elsewhere", 5)),
            deletions = listOf(deletion("b", 9)),
            cloud = listOf(deletedInCloud("a", 6), inCloud(note("b", "deleted here", 5)))
        )

        assertEquals(listOf("deleted elsewhere"), texts(plan.remove))
        assertEquals(listOf("b"), plan.deleteFromCloud.map { it.syncId })
        assertTrue(plan.save.isEmpty())
    }

    @Test
    fun anEditMadeAfterADeletionBringsTheItemBack() {
        val plan = plan(
            local = listOf(note("a", "edited here", 9)),
            deletions = listOf(deletion("b", 5)),
            cloud = listOf(deletedInCloud("a", 6), inCloud(note("b", "edited elsewhere", 8)))
        )

        assertEquals(listOf("edited here"), texts(plan.upload))
        assertEquals(listOf("edited elsewhere"), texts(plan.save))
        assertTrue(plan.remove.isEmpty() && plan.deleteFromCloud.isEmpty())
    }

    @Test
    fun differentItemsThatShareAnOldNumberAreBothKept() {
        val plan = plan(
            local = listOf(note("1", "mine", 5, created = 100, id = 1)),
            cloud = listOf(inCloud(note("1", "theirs", 9, created = 200)))
        )

        assertEquals(setOf("mine", "theirs"), texts(plan.save).toSet())
        assertEquals("new-id", plan.upload.single().syncId)
    }
}
