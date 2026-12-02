
package devtrack_api.service;

import devtrack_api.dto.CommentRequest;
import devtrack_api.entity.Comment;
import devtrack_api.entity.Issue;
import devtrack_api.entity.Project;
import devtrack_api.entity.User;
import devtrack_api.enums.UserRole;
import devtrack_api.exception.ResourceNotFoundException;
import devtrack_api.repository.CommentRepository;
import devtrack_api.repository.IssueRepository;
import devtrack_api.repository.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private IssueRepository issueRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CommentService commentService;

    private User user;
    private Issue issue;
    private Project project;

    @BeforeEach
    void setUp() {
        user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);
        user.setName("Test User");
        user.setRole(UserRole.DEVELOPER);
        user.setEmail("test@example.com");

        project = new Project();
        ReflectionTestUtils.setField(project, "id", 1L);

        issue = new Issue();
        ReflectionTestUtils.setField(issue, "id", 2L);
        issue.setProject(project);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "test@example.com",
                        null,
                        List.of()
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private Comment createComment() {
        Comment comment = new Comment();
        ReflectionTestUtils.setField(comment, "id", 3L);
        comment.setContent("Original comment");
        comment.setIssue(issue);
        comment.setUser(user);
        return comment;
    }

    @Test
    void createCommentShouldSaveComment() {
        CommentRequest request = new CommentRequest();
        request.setContent("New comment");

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> {
                    Comment comment = invocation.getArgument(0);
                    ReflectionTestUtils.setField(comment, "id", 3L);
                    return comment;
                });

        var result = commentService.createComment(1L, 2L, request);

        assertEquals("New comment", result.getContent());

        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void createCommentShouldThrowWhenIssueMissing() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.createComment(
                        1L, 2L, new CommentRequest()
                )
        );
    }

    @Test
    void createCommentShouldRejectWrongProject() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.createComment(
                        99L, 2L, new CommentRequest()
                )
        );

        verifyNoInteractions(userRepository, commentRepository);
    }

    @Test
    void createCommentShouldThrowWhenUserMissing() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> commentService.createComment(
                        1L, 2L, new CommentRequest()
                )
        );
    }

    @Test
    void getIssueCommentsShouldReturnComments() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(commentRepository.findByIssueIdOrderByCreatedAtAsc(2L))
                .thenReturn(List.of(createComment()));

        var result = commentService.getIssueComments(1L, 2L);

        assertEquals(1, result.size());
        assertEquals("Original comment", result.get(0).getContent());
    }

    @Test
    void updateCommentShouldUpdateOwnComment() {
        Comment comment = createComment();

        CommentRequest request = new CommentRequest();
        request.setContent("Updated comment");

        when(commentRepository.findById(3L))
                .thenReturn(Optional.of(comment));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = commentService.updateComment(1L, 2L, 3L, request);

        assertEquals("Updated comment", result.getContent());
    }

    @Test
    void updateCommentShouldRejectAnotherUsersComment() {
        Comment comment = createComment();

        User anotherUser = new User();
        ReflectionTestUtils.setField(anotherUser, "id", 9L);
        anotherUser.setRole(UserRole.DEVELOPER);

        when(commentRepository.findById(3L))
                .thenReturn(Optional.of(comment));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(anotherUser));

        assertThrows(
                AccessDeniedException.class,
                () -> commentService.updateComment(
                        1L, 2L, 3L, new CommentRequest()
                )
        );

        verify(commentRepository, never()).save(any());
    }

    @Test
    void adminShouldUpdateAnotherUsersComment() {
        Comment comment = createComment();

        User admin = new User();
        ReflectionTestUtils.setField(admin, "id", 9L);
        admin.setRole(UserRole.ADMIN);

        CommentRequest request = new CommentRequest();
        request.setContent("Admin updated this");

        when(commentRepository.findById(3L))
                .thenReturn(Optional.of(comment));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(admin));

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = commentService.updateComment(1L, 2L, 3L, request);

        assertEquals("Admin updated this", result.getContent());
    }

    @Test
    void deleteCommentShouldDeleteOwnComment() {
        Comment comment = createComment();

        when(commentRepository.findById(3L))
                .thenReturn(Optional.of(comment));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        commentService.deleteComment(1L, 2L, 3L);

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteCommentShouldRejectAnotherUsersComment() {
        Comment comment = createComment();

        User anotherUser = new User();
        ReflectionTestUtils.setField(anotherUser, "id", 9L);
        anotherUser.setRole(UserRole.DEVELOPER);

        when(commentRepository.findById(3L))
                .thenReturn(Optional.of(comment));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(anotherUser));

        assertThrows(
                AccessDeniedException.class,
                () -> commentService.deleteComment(1L, 2L, 3L)
        );

        verify(commentRepository, never()).delete(any());
    }
}
