import { Injectable } from '@angular/core';
import { Member } from '../../models/member.model';
import { Resource } from './resource';
@Injectable({ providedIn: 'root' })
export class MemberService extends Resource<Member> {
  constructor() {
    super('/api/members');
  }
}
