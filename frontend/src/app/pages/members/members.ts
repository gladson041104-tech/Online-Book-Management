import { Component, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Records } from '../../core/records';
import { Member } from '../../models/member.model';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-members',
  templateUrl: './members.html',
})
export class Members extends Records<Member> {
  api = this.lib.memberApi;
  noun = 'Member';
  password = '';
  clean() {
    return { name: '', email: '', phone: '', address: '' };
  }
  override open(item?: Member, del = false) {
    this.password = '';
    super.open(item, del);
  }
  itemLabel() {
    return this.draft.name || '';
  }
  override payload() {
    return { ...super.payload(), ...(this.password ? { password: this.password } : {}) };
  }
  filtered = computed(() =>
    this.lib.members().filter((m) => this.match(m.name, m.email, m.phone, m.id)),
  );
  count(id: number) {
    return this.lib.active().filter((x) => x.memberId === id).length;
  }
}
