/*
 * Copyright 2007, 2008, 2009 Duncan McGregor
 *
 * This file is part of Rococoa, a library to allow Java to talk to Cocoa.
 *
 * Rococoa is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Rococoa is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Rococoa.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.rococoa.cocoa.appkit;

import java.lang.ref.Reference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.rococoa.Foundation;
import org.rococoa.ObjCObject;
import org.rococoa.Rococoa;
import org.rococoa.cocoa.foundation.NSArray;
import org.rococoa.cocoa.foundation.NSInteger;
import org.rococoa.test.RococoaTestCase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test case for mapping of NSOperationQueue.
 */
class NSOperationQueueTest extends RococoaTestCase {

    NSOperationQueue fixture;

    @BeforeEach
    public void setUp() {
        fixture = NSOperationQueue.alloc().init();
    }

    private static class RunnableHolder {
        final boolean[] results;
        final ObjCObject[] runnables;
        final NSInvocationOperation[] ops;
        public RunnableHolder(int numItems) {
            this.results = new boolean[numItems];
            runnables = new ObjCObject[numItems];
            ops = new NSInvocationOperation[numItems];
            for(int i=0; i < ops.length; i++) {
                int j = i;
                Runnable r = () -> {
                    synchronized(results) {
                        results[j] = true;
                    }
                };
                ops[i] = NSInvocationOperation.alloc();
                runnables[i] = Rococoa.proxy(r);
                ops[i].initWithTarget_selector_object(runnables[i].id(), Foundation.selector("run"), null);
            }
        }
        public void addOperations(NSOperationQueue queue) {
            for(NSOperation op : ops) {
                queue.addOperation(op);
            }
        }
        public void addOperationsAndWait(NSOperationQueue queue, boolean wait) {
            queue.addOperations_waitUntilFinished(NSArray.arrayWithObjects(ops), wait);
        }
        public void checkResults() {
            List<Integer> incomplete = new ArrayList<>(results.length);
            synchronized(results) {
                for(int i=0; i < results.length; i++) {
                    if (!results[i]) incomplete.add(i);
                }
            }
            assertEquals(0, incomplete.size(), "Failed for items: " + incomplete);
        }
    }

    /**
     * Test of addOperation method, of class NSOperationQueue.
     */
    @Test
    public void testAddOperation() throws InterruptedException {
        RunnableHolder runnables = new RunnableHolder(250);
        runnables.addOperations(fixture);
        fixture.waitUntilAllOperationsAreFinished();
        assertEquals(0, fixture.operationCount().intValue());
        runnables.checkResults();
    }

    /**
     * Test of addOperations_waitUntilFinished method, of class NSOperationQueue.
     */
    @Test
    public void testAddOperations_waitUntilFinished() {
        RunnableHolder runnables = new RunnableHolder(250);
        runnables.addOperationsAndWait(fixture, true);
        runnables.checkResults();
        // the operations are finished, but the queue may remove the last ones a little later
        fixture.waitUntilAllOperationsAreFinished();
        assertEquals(0, fixture.operationCount().intValue());

        // without waiting
        runnables = new RunnableHolder(250);
        runnables.addOperationsAndWait(fixture, false);
        fixture.waitUntilAllOperationsAreFinished();
        assertEquals(0, fixture.operationCount().intValue());
        runnables.checkResults();
    }

    /**
     * Test of cancelAllOperations method, of class NSOperationQueue.
     */
    @Test
    public void testCancelAllOperations() throws InterruptedException {
        // one at a time, and the first one runs until the others are cancelled
        fixture.setMaxConcurrentOperationCount(new NSInteger(1));
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch cancelled = new CountDownLatch(1);
        AtomicInteger runs = new AtomicInteger();
        ObjCObject target = Rococoa.proxy((Runnable) () -> {
            runs.incrementAndGet();
            started.countDown();
            try {
                cancelled.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        NSInvocationOperation[] ops = new NSInvocationOperation[250];
        for (int i = 0; i < ops.length; i++) {
            ops[i] = NSInvocationOperation.alloc().initWithTarget_selector_object(target.id(), Foundation.selector("run"), null);
            fixture.addOperation(ops[i]);
        }
        assertTrue(started.await(10, TimeUnit.SECONDS), "the first operation runs");
        fixture.cancelAllOperations();
        cancelled.countDown();
        fixture.waitUntilAllOperationsAreFinished();
        assertEquals(0, fixture.operationCount().intValue());
        assertEquals(1, runs.get(), "the others are cancelled");
        assertTrue(ops[ops.length - 1].isCancelled());
        Reference.reachabilityFence(target);
    }

    /**
     * Test of isSuspended method, of class NSOperationQueue.
     */
    @Test
    public void testIsSuspended() { 
        assertFalse(fixture.isSuspended());
        fixture.setSuspended(true);
        assertTrue(fixture.isSuspended());
        fixture.setSuspended(false);
        assertFalse(fixture.isSuspended());
    }

    /**
     * Test of maxConcurrentOperationCount method, of class NSOperationQueue.
     */
    @Test
    public void testMaxConcurrentOperationCount() {
        assertEquals(NSOperationQueue.NSOperationQueueDefaultMaxConcurrentOperationCount, fixture.maxConcurrentOperationCount().intValue());
        fixture.setMaxConcurrentOperationCount(new NSInteger(5));
        assertEquals(new NSInteger(5), fixture.maxConcurrentOperationCount());
    }

    /**
     * Test of name method, of class NSOperationQueue.
     */
    @Test
    public void testName() {
        assertNotSame("foo", fixture.name());
        fixture.setName("foo");
        assertEquals("foo", fixture.name());
    }

    /**
     * Test of operationCount method, of class NSOperationQueue.
     */
    @Test
    public void testOperationCount() {
        int numItems = 250;
        RunnableHolder runnables = new RunnableHolder(numItems);
        // suspended, so that none finishes before it is counted
        fixture.setSuspended(true);
        runnables.addOperations(fixture);
        assertEquals(numItems, fixture.operationCount().intValue());
        fixture.setSuspended(false);
        fixture.waitUntilAllOperationsAreFinished();
        assertEquals(0, fixture.operationCount().intValue());
        runnables.checkResults();
    }

    /**
     * Test of operations method, of class NSOperationQueue.
     */
    @Test
    public void testOperations() {
        int numItems = 250;
        RunnableHolder runnables = new RunnableHolder(numItems);
        // suspended, so that none finishes before it is counted
        fixture.setSuspended(true);
        runnables.addOperations(fixture);
        assertEquals(numItems, fixture.operations().count(), "Should have all operations");
        fixture.setSuspended(false);
        fixture.waitUntilAllOperationsAreFinished();
        assertEquals(0, fixture.operations().count(), "Should have completed all operations");
        runnables.checkResults();
    }
}