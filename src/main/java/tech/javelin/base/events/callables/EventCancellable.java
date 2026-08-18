package tech.javelin.base.events.callables;

import com.eventapi.events.Cancellable;
import com.eventapi.events.Event;

public abstract class EventCancellable implements Event, Cancellable {
   private boolean cancelled;

   protected EventCancellable() {
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void setCancelled(boolean state) {
      this.cancelled = state;
   }

   public void cancel() {
      this.cancelled = true;
   }
}
