package ch.rasc.jgit;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.PushCommand;
import org.eclipse.jgit.api.RemoteAddCommand;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.SshTransport;
import org.eclipse.jgit.transport.URIish;
import org.eclipse.jgit.transport.sshd.SshdSessionFactoryBuilder;
import org.eclipse.jgit.util.FS;

public class Remote {

  public static void main(String[] args)
      throws IllegalStateException, GitAPIException, IOException, URISyntaxException {

    Path repoPath = Paths.get("./test_repo");
    try (Git git = Git.init().setDirectory(repoPath.toFile()).call()) {

      Files.writeString(repoPath.resolve("README.md"), "# test_repo");
      git.add().addFilepattern("README.md").call();
      git.commit().setMessage("first commit").setAuthor("author", "author@email.com")
          .call();
      String currentBranch = git.getRepository().getBranch();

      // git remote add origin git@github.com:ralscha/test_repo.git
      RemoteAddCommand remoteAddCommand = git.remoteAdd();
      remoteAddCommand.setName("origin");
      remoteAddCommand.setUri(new URIish("git@github.com:ralscha/test_repo.git"));
      remoteAddCommand.call();

      // git push -u origin <current branch>
      PushCommand pushCommand = git.push();
      pushCommand.add(currentBranch);
      pushCommand.setRemote("origin");
      pushCommand.call();

      // pushCommand.setCredentialsProvider(new
      // UsernamePasswordCredentialsProvider("username", "personal-access-token"));

      var home = FS.DETECTED.userHome();
      try (var sshSessionFactory = new SshdSessionFactoryBuilder()
          .setHomeDirectory(home)
          .setSshDirectory(home.toPath().resolve(".ssh").toFile())
          .setDefaultIdentities(sshDir -> List.of(Path.of("c:/path/to/my/private_key")))
          .build(null)) {
        pushCommand = git.push();
        pushCommand.setTransportConfigCallback(transport -> {
          SshTransport sshTransport = (SshTransport) transport;
          sshTransport.setSshSessionFactory(sshSessionFactory);
        });
        pushCommand.add(currentBranch);
        pushCommand.setRemote("origin");
        pushCommand.call();
      }
    }
  }

}
